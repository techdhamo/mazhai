/**
 * API Route: GET /api/auth/entitlements
 * Fetch user entitlements from database (server-side only)
 * This prevents client-side tampering
 */

import { NextResponse } from 'next/server';
import { getSession } from '@/lib/auth/session';
import { getUserEntitlements } from '@/lib/db/entitlements';
import type { EntitlementsResponse } from '@/types/entitlements';

export async function GET() {
  try {
    // Get session from secure HTTP-only cookie
    const session = await getSession();
    
    if (!session) {
      return NextResponse.json<EntitlementsResponse>(
        {
          success: false,
          error: 'Not authenticated',
        },
        { status: 401 }
      );
    }
    
    // Fetch entitlements from database
    const entitlements = await getUserEntitlements(session.userId);
    
    if (!entitlements) {
      return NextResponse.json<EntitlementsResponse>(
        {
          success: false,
          error: 'Entitlements not found',
        },
        { status: 404 }
      );
    }
    
    // Return entitlements
    return NextResponse.json<EntitlementsResponse>({
      success: true,
      entitlements,
    });
  } catch (error) {
    console.error('Error fetching entitlements:', error);
    return NextResponse.json<EntitlementsResponse>(
      {
        success: false,
        error: 'Internal server error',
      },
      { status: 500 }
    );
  }
}
