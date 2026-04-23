/**
 * API Route: POST /api/auth/login
 * Login user and create secure session
 */

import { NextRequest, NextResponse } from 'next/server';
import { createSession, setSessionCookie } from '@/lib/auth/session';
import { getUserEntitlements, createUserEntitlements } from '@/lib/db/entitlements';

interface LoginRequest {
  email: string;
  password: string;
}

export async function POST(request: NextRequest) {
  try {
    const body: LoginRequest = await request.json();
    const { email, password } = body;
    
    // Validate credentials (replace with actual authentication)
    // In production: verify against database, check password hash, etc.
    if (!email || !password) {
      return NextResponse.json(
        { success: false, error: 'Email and password required' },
        { status: 400 }
      );
    }
    
    // Simulated user lookup - replace with actual database query
    // In production: const user = await prisma.user.findUnique({ where: { email } });
    const userId = `user_${Date.now()}`;
    
    // Get or create user entitlements
    let entitlements = await getUserEntitlements(userId);
    if (!entitlements) {
      entitlements = await createUserEntitlements(userId, email, 'FREE');
    }
    
    // Create secure session token
    const token = await createSession({
      userId,
      email,
      tier: entitlements.tier,
    });
    
    // Set HTTP-only cookie
    await setSessionCookie(token);
    
    return NextResponse.json({
      success: true,
      user: {
        id: userId,
        email,
        tier: entitlements.tier,
      },
      entitlements,
    });
  } catch (error) {
    console.error('Login error:', error);
    return NextResponse.json(
      { success: false, error: 'Internal server error' },
      { status: 500 }
    );
  }
}
