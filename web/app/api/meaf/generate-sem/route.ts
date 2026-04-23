/**
 * API Route: POST /api/meaf/generate-sem
 * Generate Signed Entitlement Manifest for authenticated user
 */

import { NextResponse } from 'next/server';
import { getSession } from '@/lib/auth/session';
import { generateSEM } from '@/lib/meaf/sem-generator';
import { getAllCatalogEntries, getTierPolicies, getUserOverrides, cacheSEM } from '@/lib/meaf/database';

const SEM_VERSION = '1.0.0';

export async function POST() {
  try {
    const session = await getSession();
    
    if (!session) {
      return NextResponse.json(
        { success: false, error: 'Not authenticated' },
        { status: 401 }
      );
    }
    
    // Fetch all required data from database
    const [catalogEntries, tierPolicies, userOverrides] = await Promise.all([
      getAllCatalogEntries(),
      getTierPolicies(session.tier),
      getUserOverrides(session.userId),
    ]);
    
    // Generate SEM
    const semToken = await generateSEM({
      userId: session.userId,
      tier: session.tier,
      catalogEntries,
      tierPolicies,
      userOverrides,
    });
    
    // Cache SEM in database for quick retrieval
    await cacheSEM(session.userId, session.tier, semToken, SEM_VERSION);
    
    return NextResponse.json({
      success: true,
      sem: semToken,
      version: SEM_VERSION,
      expiresIn: 7 * 24 * 60 * 60 * 1000, // 7 days
    });
  } catch (error) {
    console.error('SEM generation error:', error);
    return NextResponse.json(
      { success: false, error: 'Failed to generate SEM' },
      { status: 500 }
    );
  }
}
