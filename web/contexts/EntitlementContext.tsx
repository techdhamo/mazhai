'use client';

/**
 * MEAF: EntitlementProvider React Context
 * Provides local-first entitlement checking with SEM caching
 */

import React, { createContext, useContext, useState, useEffect, useCallback } from 'react';
import { verifySEM, getGrantForPath, getAttributeFromSEM, shouldRefreshSEM } from '@/lib/meaf/sem-generator';
import type { SignedEntitlementManifest, EntitlementContextValue, EntitlementCheckResult, AttributeLookupResult } from '@/types/meaf';

const EntitlementContext = createContext<EntitlementContextValue | null>(null);

interface EntitlementProviderProps {
  children: React.ReactNode;
  initialSEM?: string | null;
}

export function EntitlementProvider({ children, initialSEM }: EntitlementProviderProps) {
  const [sem, setSem] = useState<SignedEntitlementManifest | null>(null);
  const [isLoading, setIsLoading] = useState(true);
  const [semToken, setSemToken] = useState<string | null>(initialSEM || null);

  /**
   * Fetch SEM from server (v2 with recursive CTE)
   */
  const fetchSEM = useCallback(async () => {
    try {
      setIsLoading(true);
      
      const response = await fetch('/api/meaf/generate-sem-v2', {
        method: 'POST',
      });
      
      if (!response.ok) {
        console.error('Failed to fetch SEM');
        setSem(null);
        return;
      }
      
      const data = await response.json();
      
      if (data.success && data.sem) {
        const verified = await verifySEM(data.sem);
        if (verified) {
          setSem(verified);
          setSemToken(data.sem);
          
          // Cache in localStorage for offline access
          localStorage.setItem('meaf_sem', data.sem);
          localStorage.setItem('meaf_sem_version', data.version);
        }
      }
    } catch (error) {
      console.error('Error fetching SEM:', error);
    } finally {
      setIsLoading(false);
    }
  }, []);

  /**
   * Initialize SEM on mount
   */
  useEffect(() => {
    const initializeSEM = async () => {
      // Try to load from localStorage first
      const cachedSEM = localStorage.getItem('meaf_sem');
      
      if (cachedSEM) {
        const verified = await verifySEM(cachedSEM);
        if (verified) {
          setSem(verified);
          setSemToken(cachedSEM);
          setIsLoading(false);
          
          // Check if refresh needed
          if (shouldRefreshSEM(verified)) {
            fetchSEM();
          }
          return;
        }
      }
      
      // No valid cached SEM, fetch from server
      await fetchSEM();
    };
    
    initializeSEM();
  }, [fetchSEM]);

  /**
   * Check if user can access a path
   */
  const canAccess = useCallback((path: string): boolean => {
    if (!sem) return false;
    
    const grant = getGrantForPath(sem, path);
    return grant?.allowed || false;
  }, [sem]);

  /**
   * Check access with detailed result
   */
  const checkAccess = useCallback((path: string): EntitlementCheckResult => {
    if (!sem) {
      return {
        allowed: false,
        reason: 'No entitlements loaded',
      };
    }
    
    const grant = getGrantForPath(sem, path);
    
    if (!grant) {
      return {
        allowed: false,
        reason: 'Path not found in entitlements',
      };
    }
    
    if (!grant.allowed) {
      // Determine upgrade tier needed
      const upgradeRequired = sem.tier === 'GUEST' ? 'FREE' : 'PRO';
      
      return {
        allowed: false,
        reason: 'Access denied for current tier',
        upgradeRequired,
      };
    }
    
    // Check for expiring overrides
    const override = sem.overrides.find(o => o.path === path);
    if (override && override.expiresAt) {
      return {
        allowed: true,
        expiresAt: override.expiresAt,
      };
    }
    
    return { allowed: true };
  }, [sem]);

  /**
   * Get attribute value
   */
  const getAttribute = useCallback(<T = any>(path: string, defaultValue?: T): T => {
    if (!sem) return defaultValue as T;
    return getAttributeFromSEM(sem, path, defaultValue);
  }, [sem]);

  /**
   * Get attribute with metadata
   */
  const getAttributeWithMeta = useCallback(<T = any>(path: string): AttributeLookupResult<T> | null => {
    if (!sem) return null;
    
    const value = getAttributeFromSEM<T>(sem, path);
    
    // Determine source
    const override = sem.overrides.find(o => path.startsWith(o.path));
    if (override) {
      return {
        value,
        source: 'override',
        expiresAt: override.expiresAt || undefined,
      };
    }
    
    const grant = getGrantForPath(sem, path);
    if (grant && 'inheritedFrom' in grant) {
      return {
        value,
        source: 'tier',
      };
    }
    
    return {
      value,
      source: 'default',
    };
  }, [sem]);

  /**
   * Check if user has a specific feature
   */
  const hasFeature = useCallback((domain: string, product: string, feature: string): boolean => {
    const path = `${domain}.${product}.${feature}`;
    return canAccess(path);
  }, [canAccess]);

  /**
   * Get maximum value for an attribute
   */
  const getMaxValue = useCallback((attributePath: string): number => {
    const value = getAttribute<number>(attributePath, 0);
    return typeof value === 'number' ? value : 0;
  }, [getAttribute]);

  /**
   * Refresh entitlements from server
   */
  const refreshEntitlements = useCallback(async () => {
    await fetchSEM();
  }, [fetchSEM]);

  const value: EntitlementContextValue = {
    sem,
    isLoading,
    canAccess,
    checkAccess,
    getAttribute,
    getAttributeWithMeta,
    hasFeature,
    getMaxValue,
    refreshEntitlements,
  };

  return (
    <EntitlementContext.Provider value={value}>
      {children}
    </EntitlementContext.Provider>
  );
}

/**
 * Hook to use entitlement context
 */
export function useEntitlements(): EntitlementContextValue {
  const context = useContext(EntitlementContext);
  
  if (!context) {
    throw new Error('useEntitlements must be used within EntitlementProvider');
  }
  
  return context;
}
