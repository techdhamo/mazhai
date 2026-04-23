/**
 * Database operations for user entitlements
 * In production, replace this with actual database calls (Prisma, MongoDB, etc.)
 */

import { UserEntitlements, TIER_LIMITS } from '@/types/entitlements';

// Simulated database - replace with actual database in production
const entitlementsDB = new Map<string, UserEntitlements>();

/**
 * Get user entitlements from database
 */
export async function getUserEntitlements(userId: string): Promise<UserEntitlements | null> {
  // Simulated database query
  // In production: const entitlements = await prisma.userEntitlements.findUnique({ where: { userId } });
  
  const entitlements = entitlementsDB.get(userId);
  
  if (!entitlements) {
    return null;
  }
  
  // Check if PRO tier has expired
  if (entitlements.tier === 'PRO' && entitlements.expiresAt && Date.now() > entitlements.expiresAt) {
    // Downgrade to FREE tier
    const downgraded = await downgradeToFreeTier(userId);
    return downgraded;
  }
  
  return entitlements;
}

/**
 * Create default entitlements for new user
 */
export async function createUserEntitlements(
  userId: string,
  email: string,
  tier: 'GUEST' | 'FREE' | 'PRO' = 'FREE'
): Promise<UserEntitlements> {
  const limits = TIER_LIMITS[tier];
  
  const entitlements: UserEntitlements = {
    userId,
    tier,
    maxFileSize: limits.maxFileSize,
    aiQueriesPerDay: limits.aiQueriesPerDay,
    historyLimit: limits.historyLimit,
    features: { ...limits.features },
    createdAt: Date.now(),
    updatedAt: Date.now(),
  };
  
  // Simulated database insert
  // In production: await prisma.userEntitlements.create({ data: entitlements });
  entitlementsDB.set(userId, entitlements);
  
  return entitlements;
}

/**
 * Upgrade user to PRO tier
 */
export async function upgradeToProTier(userId: string, durationDays: number = 30): Promise<UserEntitlements> {
  const limits = TIER_LIMITS.PRO;
  const expiresAt = Date.now() + durationDays * 24 * 60 * 60 * 1000;
  
  const entitlements: UserEntitlements = {
    userId,
    tier: 'PRO',
    maxFileSize: limits.maxFileSize,
    aiQueriesPerDay: limits.aiQueriesPerDay,
    historyLimit: limits.historyLimit,
    features: { ...limits.features },
    expiresAt,
    createdAt: Date.now(),
    updatedAt: Date.now(),
  };
  
  // Simulated database update
  // In production: await prisma.userEntitlements.update({ where: { userId }, data: entitlements });
  entitlementsDB.set(userId, entitlements);
  
  return entitlements;
}

/**
 * Downgrade user to FREE tier
 */
export async function downgradeToFreeTier(userId: string): Promise<UserEntitlements> {
  const limits = TIER_LIMITS.FREE;
  
  const existing = entitlementsDB.get(userId);
  const entitlements: UserEntitlements = {
    userId,
    tier: 'FREE',
    maxFileSize: limits.maxFileSize,
    aiQueriesPerDay: limits.aiQueriesPerDay,
    historyLimit: limits.historyLimit,
    features: { ...limits.features },
    createdAt: existing?.createdAt || Date.now(),
    updatedAt: Date.now(),
  };
  
  // Simulated database update
  // In production: await prisma.userEntitlements.update({ where: { userId }, data: entitlements });
  entitlementsDB.set(userId, entitlements);
  
  return entitlements;
}

/**
 * Validate file size against user's entitlements
 */
export async function validateFileSize(userId: string, fileSize: number): Promise<{ valid: boolean; maxSize: number; error?: string }> {
  const entitlements = await getUserEntitlements(userId);
  
  if (!entitlements) {
    return {
      valid: false,
      maxSize: TIER_LIMITS.GUEST.maxFileSize,
      error: 'User entitlements not found',
    };
  }
  
  if (fileSize > entitlements.maxFileSize) {
    return {
      valid: false,
      maxSize: entitlements.maxFileSize,
      error: `File size exceeds ${entitlements.tier} tier limit of ${formatBytes(entitlements.maxFileSize)}`,
    };
  }
  
  return {
    valid: true,
    maxSize: entitlements.maxFileSize,
  };
}

/**
 * Format bytes to human-readable string
 */
function formatBytes(bytes: number): string {
  if (bytes < 1024) return `${bytes} B`;
  if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(0)} KB`;
  if (bytes < 1024 * 1024 * 1024) return `${(bytes / (1024 * 1024)).toFixed(0)} MB`;
  return `${(bytes / (1024 * 1024 * 1024)).toFixed(0)} GB`;
}
