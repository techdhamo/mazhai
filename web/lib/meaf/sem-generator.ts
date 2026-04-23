/**
 * MEAF: Signed Entitlement Manifest (SEM) Generator
 * Creates compressed JWT containing user's entire permission tree
 */

import { SignJWT, jwtVerify } from 'jose';
import type { SignedEntitlementManifest, UserTier, TierPolicy, UserOverride, EntitlementCatalogEntry } from '@/types/meaf';

const SECRET_KEY = process.env.JWT_SECRET || 'your-secret-key-change-in-production';
const key = new TextEncoder().encode(SECRET_KEY);
const SEM_VERSION = '1.0.0';

interface SEMGenerationInput {
  userId: string;
  tier: UserTier;
  catalogEntries: EntitlementCatalogEntry[];
  tierPolicies: TierPolicy[];
  userOverrides: UserOverride[];
}

/**
 * Generate a Signed Entitlement Manifest (SEM) for a user
 * This creates a flattened permission tree for O(1) lookups
 */
export async function generateSEM(input: SEMGenerationInput): Promise<string> {
  const { userId, tier, catalogEntries, tierPolicies, userOverrides } = input;
  
  const now = Date.now();
  const expiresAt = now + 7 * 24 * 60 * 60 * 1000; // 7 days
  
  // Build flattened grants map
  const grants: SignedEntitlementManifest['grants'] = {};
  
  // 1. Apply default catalog entries
  for (const entry of catalogEntries) {
    grants[entry.path] = {
      allowed: entry.defaultGrantStatus === 'ALLOW',
      attributes: { ...entry.defaultAttributes },
    };
  }
  
  // 2. Apply tier policies (override defaults)
  const relevantPolicies = tierPolicies
    .filter(p => p.tier === tier)
    .sort((a, b) => b.priority - a.priority); // Higher priority first
  
  for (const policy of relevantPolicies) {
    if (grants[policy.catalogPath]) {
      grants[policy.catalogPath] = {
        allowed: policy.grantStatus === 'ALLOW',
        attributes: {
          ...grants[policy.catalogPath].attributes,
          ...policy.attributeValues,
        },
      };
    } else {
      grants[policy.catalogPath] = {
        allowed: policy.grantStatus === 'ALLOW',
        attributes: { ...policy.attributeValues },
      };
    }
  }
  
  // 3. Apply inheritance (child inherits from parent if not explicitly set)
  for (const entry of catalogEntries) {
    if (entry.parentPath && !grants[entry.path]) {
      const parentGrant = grants[entry.parentPath];
      if (parentGrant) {
        grants[entry.path] = {
          allowed: parentGrant.allowed,
          attributes: { ...parentGrant.attributes },
          inheritedFrom: entry.parentPath,
        };
      }
    }
  }
  
  // 4. Apply user overrides (highest priority)
  const activeOverrides: SignedEntitlementManifest['overrides'] = [];
  
  for (const override of userOverrides) {
    // Check if override is still valid
    if (override.expiresAt && override.expiresAt < now) {
      continue; // Expired
    }
    
    if (grants[override.catalogPath]) {
      grants[override.catalogPath] = {
        allowed: override.grantStatus === 'ALLOW',
        attributes: {
          ...grants[override.catalogPath].attributes,
          ...override.attributeValues,
        },
      };
    } else {
      grants[override.catalogPath] = {
        allowed: override.grantStatus === 'ALLOW',
        attributes: { ...override.attributeValues },
      };
    }
    
    activeOverrides.push({
      path: override.catalogPath,
      expiresAt: override.expiresAt,
      reason: override.reason,
    });
  }
  
  // Create manifest
  const manifest: Omit<SignedEntitlementManifest, 'signature'> = {
    userId,
    tier,
    issuedAt: now,
    expiresAt,
    version: SEM_VERSION,
    grants,
    overrides: activeOverrides,
  };
  
  // Sign with JWT
  const token = await new SignJWT({ manifest })
    .setProtectedHeader({ alg: 'HS256', typ: 'SEM' })
    .setIssuedAt()
    .setExpirationTime('7d')
    .sign(key);
  
  return token;
}

/**
 * Verify and decode a SEM token
 */
export async function verifySEM(token: string): Promise<SignedEntitlementManifest | null> {
  try {
    const verified = await jwtVerify(token, key);
    const payload = verified.payload as any;
    
    if (!payload.manifest) {
      return null;
    }
    
    const manifest = payload.manifest as Omit<SignedEntitlementManifest, 'signature'>;
    
    // Check if SEM has expired
    if (manifest.expiresAt && Date.now() > manifest.expiresAt) {
      return null;
    }
    
    // Add signature for tamper detection
    return {
      ...manifest,
      signature: token.split('.')[2], // JWT signature part
    };
  } catch (error) {
    console.error('SEM verification failed:', error);
    return null;
  }
}

/**
 * Check if a SEM needs refresh
 */
export function shouldRefreshSEM(sem: SignedEntitlementManifest): boolean {
  const now = Date.now();
  const timeUntilExpiry = sem.expiresAt - now;
  const refreshThreshold = 24 * 60 * 60 * 1000; // Refresh if < 24 hours left
  
  return timeUntilExpiry < refreshThreshold;
}

/**
 * Extract grants for a specific path (with inheritance)
 */
export function getGrantForPath(
  sem: SignedEntitlementManifest,
  path: string
): { allowed: boolean; attributes: Record<string, any> } | null {
  // Direct match
  if (sem.grants[path]) {
    return sem.grants[path];
  }
  
  // Check parent paths (inheritance)
  const pathParts = path.split('.');
  for (let i = pathParts.length - 1; i > 0; i--) {
    const parentPath = pathParts.slice(0, i).join('.');
    if (sem.grants[parentPath]) {
      return {
        ...sem.grants[parentPath],
        attributes: {
          ...sem.grants[parentPath].attributes,
          inheritedFrom: parentPath,
        },
      };
    }
  }
  
  return null;
}

/**
 * Get attribute value from SEM
 */
export function getAttributeFromSEM<T = any>(
  sem: SignedEntitlementManifest,
  attributePath: string,
  defaultValue?: T
): T {
  const grant = getGrantForPath(sem, attributePath);
  
  if (!grant) {
    return defaultValue as T;
  }
  
  // Extract attribute name from path
  const pathParts = attributePath.split('.');
  const attributeName = pathParts[pathParts.length - 1];
  
  // Check if attribute exists in grant
  if (grant.attributes && attributeName in grant.attributes) {
    return grant.attributes[attributeName] as T;
  }
  
  // Check if the entire attributes object has a 'value' key
  if (grant.attributes && 'value' in grant.attributes) {
    return grant.attributes.value as T;
  }
  
  return defaultValue as T;
}
