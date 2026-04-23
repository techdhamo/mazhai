/**
 * MEAF: Mazhai Entitlement & Authorization Framework
 * Hierarchical policy model for fine-grained access control
 */

export type GrantStatus = 'ALLOW' | 'DENY';
export type UserTier = 'GUEST' | 'FREE' | 'PRO';

/**
 * Hierarchical path structure: Domain → Product → Sub-Product → Screen → Layout → Feature → Function → Attribute
 */
export interface EntitlementPath {
  domain: string;           // e.g., 'tools'
  product: string;          // e.g., 'hash-generator'
  subProduct?: string;      // e.g., 'sha256'
  screen?: string;          // e.g., 'main-workspace'
  layout?: string;          // e.g., 'advanced-settings-panel'
  feature?: string;         // e.g., 'file-hashing'
  function?: string;        // e.g., 'sha256_file_hash_execute'
  attribute?: string;       // e.g., 'max_file_upload_bytes'
}

/**
 * Catalog entry defining an entitlement point in the hierarchy
 */
export interface EntitlementCatalogEntry {
  id: string;
  path: string;             // Dot-notation: 'tools.hash-generator.sha256.file-hashing'
  pathLevel: 'domain' | 'product' | 'sub-product' | 'screen' | 'layout' | 'feature' | 'function' | 'attribute';
  parentPath: string | null;
  displayName: string;
  description: string;
  defaultGrantStatus: GrantStatus;
  defaultAttributes: Record<string, any>;
  createdAt: number;
  updatedAt: number;
}

/**
 * Tier-based policy mapping
 */
export interface TierPolicy {
  id: string;
  tier: UserTier;
  catalogPath: string;      // References EntitlementCatalogEntry.path
  grantStatus: GrantStatus;
  attributeValues: Record<string, any>; // JSONB - overrides for this tier
  priority: number;         // Higher priority wins in conflicts
  createdAt: number;
  updatedAt: number;
}

/**
 * User-specific override (e.g., referral rewards, temporary grants)
 */
export interface UserOverride {
  id: string;
  userId: string;
  catalogPath: string;
  grantStatus: GrantStatus;
  attributeValues: Record<string, any>;
  reason: string;           // e.g., 'Referral Reward', 'Beta Tester'
  expiresAt: number | null; // null = permanent
  createdAt: number;
  updatedAt: number;
}

/**
 * Individual grant entry in the SEM
 */
export interface GrantEntry {
  allowed: boolean;
  attributes: Record<string, any>;
  inheritedFrom?: string; // Parent path if inherited
}

/**
 * Signed Entitlement Manifest (SEM)
 * Compressed JWT containing user's entire permission tree
 */
export interface SignedEntitlementManifest {
  userId: string;
  tier: UserTier;
  issuedAt: number;
  expiresAt: number;
  version: string;          // SEM version for cache invalidation
  
  // Flattened permission tree for O(1) lookups
  grants: Record<string, GrantEntry>;
  
  // User-specific overrides
  overrides: Array<{
    path: string;
    expiresAt: number | null;
    reason: string;
  }>;
  
  // Signature for tamper detection
  signature: string;
}

/**
 * Entitlement check result
 */
export interface EntitlementCheckResult {
  allowed: boolean;
  reason?: string;
  upgradeRequired?: UserTier;
  expiresAt?: number;
}

/**
 * Attribute lookup result
 */
export interface AttributeLookupResult<T = any> {
  value: T;
  source: 'tier' | 'override' | 'default';
  expiresAt?: number;
}

/**
 * Entitlement context for React
 */
export interface EntitlementContextValue {
  sem: SignedEntitlementManifest | null;
  isLoading: boolean;
  
  // Core methods
  canAccess: (path: string) => boolean;
  checkAccess: (path: string) => EntitlementCheckResult;
  getAttribute: <T = any>(path: string, defaultValue?: T) => T;
  getAttributeWithMeta: <T = any>(path: string) => AttributeLookupResult<T> | null;
  
  // Utility methods
  hasFeature: (domain: string, product: string, feature: string) => boolean;
  getMaxValue: (attributePath: string) => number;
  
  // Refresh
  refreshEntitlements: () => Promise<void>;
}

/**
 * Pre-defined catalog paths for type safety
 */
export const MEAF_PATHS = {
  TOOLS: {
    HASH_GENERATOR: {
      BASE: 'tools.hash-generator',
      SHA256: {
        BASE: 'tools.hash-generator.sha256',
        FILE_HASHING: 'tools.hash-generator.sha256.file-hashing',
        EXECUTE: 'tools.hash-generator.sha256.file-hashing.execute',
        ATTRIBUTES: {
          MAX_FILE_SIZE: 'tools.hash-generator.sha256.file-hashing.max_file_upload_bytes',
        },
      },
      SHA512: {
        BASE: 'tools.hash-generator.sha512',
        FILE_HASHING: 'tools.hash-generator.sha512.file-hashing',
        EXECUTE: 'tools.hash-generator.sha512.file-hashing.execute',
        ATTRIBUTES: {
          MAX_FILE_SIZE: 'tools.hash-generator.sha512.file-hashing.max_file_upload_bytes',
        },
      },
      MD5: {
        BASE: 'tools.hash-generator.md5',
        FILE_HASHING: 'tools.hash-generator.md5.file-hashing',
        EXECUTE: 'tools.hash-generator.md5.file-hashing.execute',
      },
      BCRYPT: {
        BASE: 'tools.hash-generator.bcrypt',
        PASSWORD_HASHING: 'tools.hash-generator.bcrypt.password-hashing',
        EXECUTE: 'tools.hash-generator.bcrypt.password-hashing.execute',
        ATTRIBUTES: {
          MAX_COST_FACTOR: 'tools.hash-generator.bcrypt.password-hashing.max_cost_factor',
        },
      },
      ARGON2: {
        BASE: 'tools.hash-generator.argon2',
        PASSWORD_HASHING: 'tools.hash-generator.argon2.password-hashing',
        EXECUTE: 'tools.hash-generator.argon2.password-hashing.execute',
        ATTRIBUTES: {
          MAX_MEMORY: 'tools.hash-generator.argon2.password-hashing.max_memory_kb',
        },
      },
    },
    PII_REDACTOR: {
      BASE: 'tools.pii-redactor',
      EXECUTE: 'tools.pii-redactor.execute',
      ATTRIBUTES: {
        MAX_FILE_SIZE: 'tools.pii-redactor.max_file_upload_bytes',
      },
    },
    JVM_ANALYZER: {
      BASE: 'tools.jvm-analyzer',
      EXECUTE: 'tools.jvm-analyzer.execute',
      ATTRIBUTES: {
        MAX_FILE_SIZE: 'tools.jvm-analyzer.max_file_upload_bytes',
      },
    },
  },
  AI: {
    CODE_EXPLAINER: {
      BASE: 'ai.code-explainer',
      EXECUTE: 'ai.code-explainer.execute',
      ATTRIBUTES: {
        DAILY_QUOTA: 'ai.code-explainer.daily_query_limit',
      },
    },
  },
  TUTORIALS: {
    BASE: 'tutorials',
    ACCESS: 'tutorials.access',
  },
  CERTIFICATIONS: {
    BASE: 'certifications',
    ACCESS: 'certifications.access',
  },
} as const;
