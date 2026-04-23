/**
 * Mazhai Tier System Constants
 * 
 * Tier Assignment:
 * - GUEST (1): Not logged in / Anonymous users
 * - FREE (2): Logged in users (default for all registrations)
 * - PRO (3): Premium subscribers
 */

export const TIERS = {
  GUEST: {
    id: 1,
    name: 'GUEST',
    displayName: 'Guest',
    description: 'Not logged in - Limited access',
    isDefault: true, // Default for anonymous users
    requiresAuth: false,
  },
  FREE: {
    id: 2,
    name: 'FREE',
    displayName: 'Free',
    description: 'Logged in - Full basic features',
    isDefault: true, // Default for logged-in users
    requiresAuth: true,
  },
  PRO: {
    id: 3,
    name: 'PRO',
    displayName: 'Pro',
    description: 'Premium - Unlimited access',
    isDefault: false,
    requiresAuth: true,
    price: {
      monthly: 9.99,
      yearly: 99.00,
    },
  },
} as const;

export type TierId = 1 | 2 | 3;
export type TierName = 'GUEST' | 'FREE' | 'PRO';

/**
 * Get default tier for user state
 */
export function getDefaultTier(isLoggedIn: boolean): TierId {
  return isLoggedIn ? TIERS.FREE.id : TIERS.GUEST.id;
}

/**
 * Get tier display name
 */
export function getTierName(tierId: TierId): string {
  switch (tierId) {
    case 1:
      return TIERS.GUEST.displayName;
    case 2:
      return TIERS.FREE.displayName;
    case 3:
      return TIERS.PRO.displayName;
    default:
      return 'Unknown';
  }
}

/**
 * Check if user can access feature based on tier
 */
export function canAccessFeature(userTierId: TierId, requiredTierId: TierId): boolean {
  return userTierId >= requiredTierId;
}

/**
 * Feature access matrix
 */
export const FEATURE_ACCESS = {
  hashGenerator: {
    basic: TIERS.GUEST.id,      // MD5, SHA-256
    advanced: TIERS.FREE.id,     // SHA-512, SHA-3
    bcrypt: TIERS.PRO.id,        // Bcrypt, Argon2
  },
  aiChat: {
    enabled: TIERS.FREE.id,
    unlimited: TIERS.PRO.id,
  },
  aiImage: {
    enabled: TIERS.PRO.id,
  },
  dataTools: {
    basic: TIERS.FREE.id,
    advanced: TIERS.PRO.id,
  },
  api: {
    enabled: TIERS.PRO.id,
  },
} as const;

/**
 * File size limits by tier (in bytes)
 */
export const FILE_SIZE_LIMITS = {
  [TIERS.GUEST.id]: 100 * 1024 * 1024,      // 100MB
  [TIERS.FREE.id]: 1 * 1024 * 1024 * 1024,  // 1GB
  [TIERS.PRO.id]: 10 * 1024 * 1024 * 1024,  // 10GB
} as const;

/**
 * AI token limits by tier (per day)
 */
export const AI_TOKEN_LIMITS = {
  [TIERS.GUEST.id]: 0,        // No AI access
  [TIERS.FREE.id]: 100,       // 100 tokens/day
  [TIERS.PRO.id]: -1,         // Unlimited
} as const;
