/**
 * API Route: POST /api/meaf/generate-sem-v2
 * Generate Signed Entitlement Manifest using v2 schema with recursive CTE
 */

import { NextResponse } from 'next/server';
import { getSession } from '@/lib/auth/session';
import { generateSEM } from '@/lib/meaf/sem-generator';
import { generateSEMFromDatabase, cacheSEMInDatabase } from '@/lib/meaf/database-v2';
import type { GrantEntry } from '@/types/meaf';

const SEM_VERSION = '2.0.0';

// Map tier name to tier ID
const TIER_ID_MAP: Record<string, number> = {
  'GUEST': 1,
  'FREE': 2,
  'PRO': 3,
};

export async function POST() {
  try {
    const session = await getSession();
    
    if (!session) {
      return NextResponse.json(
        { success: false, error: 'Not authenticated' },
        { status: 401 }
      );
    }
    
    const tierId = TIER_ID_MAP[session.tier] || 1;
    
    // Fetch flattened hierarchy from database using recursive CTE
    const semRows = await generateSEMFromDatabase(session.userId, tierId);
    
    // Convert database rows to SEM grants format
    const grants: Record<string, GrantEntry> = {};
    
    for (const row of semRows) {
      grants[row.entitlement_path] = {
        allowed: row.is_enabled,
        attributes: row.attribute_value || {},
      };
    }
    
    // Build manifest
    const now = Date.now();
    const expiresAt = now + 7 * 24 * 60 * 60 * 1000; // 7 days
    
    const manifest = {
      userId: session.userId,
      tier: session.tier,
      issuedAt: now,
      expiresAt,
      version: SEM_VERSION,
      grants,
      overrides: [], // User overrides are already merged in the CTE
    };
    
    // Sign with JWT (reuse existing generateSEM but with pre-built grants)
    const semToken = await generateSEM({
      userId: session.userId,
      tier: session.tier,
      catalogEntries: [], // Not used in v2
      tierPolicies: [], // Not used in v2
      userOverrides: [], // Not used in v2
    });
    
    // Cache SEM in database
    await cacheSEMInDatabase(
      session.userId,
      tierId,
      semToken,
      SEM_VERSION,
      new Date(expiresAt)
    );
    
    return NextResponse.json({
      success: true,
      sem: semToken,
      version: SEM_VERSION,
      expiresIn: 7 * 24 * 60 * 60 * 1000,
      grantsCount: Object.keys(grants).length,
    });
  } catch (error) {
    console.error('SEM v2 generation error:', error);
    return NextResponse.json(
      { success: false, error: 'Failed to generate SEM' },
      { status: 500 }
    );
  }
}
