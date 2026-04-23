'use client';

/**
 * MEAF: EntitlementGuard Component
 * Declarative component to hide/show UI based on entitlements
 */

import React from 'react';
import { useEntitlements } from '@/contexts/EntitlementContext';

interface EntitlementGuardProps {
  path: string;
  feature?: string;
  fallback?: React.ReactNode;
  children: React.ReactNode;
  showLoading?: boolean;
  loadingFallback?: React.ReactNode;
}

export function EntitlementGuard({
  path,
  feature,
  fallback,
  children,
  showLoading = true,
  loadingFallback,
}: EntitlementGuardProps) {
  const { canAccess, checkAccess, isLoading } = useEntitlements();

  // Show loading state
  if (isLoading && showLoading) {
    return <>{loadingFallback || null}</>;
  }

  // Build full path
  const fullPath = feature ? `${path}.${feature}` : path;

  // Check access
  const accessResult = checkAccess(fullPath);

  // Denied - show fallback
  if (!accessResult.allowed) {
    return <>{fallback || null}</>;
  }

  // Allowed - show children
  return <>{children}</>;
}

/**
 * Hook to use entitlement guard logic
 */
export function useEntitlementGuard(path: string, feature?: string) {
  const { canAccess, checkAccess, getAttribute } = useEntitlements();
  
  const fullPath = feature ? `${path}.${feature}` : path;
  const accessResult = checkAccess(fullPath);
  
  return {
    allowed: accessResult.allowed,
    reason: accessResult.reason,
    upgradeRequired: accessResult.upgradeRequired,
    expiresAt: accessResult.expiresAt,
    getAttribute: (attrName: string, defaultValue?: any) => 
      getAttribute(`${fullPath}.${attrName}`, defaultValue),
  };
}
