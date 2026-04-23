/**
 * API Route: POST /api/tools/validate-file-size
 * Server-side validation of file size against user entitlements
 * This prevents client-side tampering
 */

import { NextRequest, NextResponse } from 'next/server';
import { getSession } from '@/lib/auth/session';
import { validateFileSize } from '@/lib/db/entitlements';

interface ValidateRequest {
  fileSize: number;
  toolId: string;
}

export async function POST(request: NextRequest) {
  try {
    const session = await getSession();
    
    if (!session) {
      return NextResponse.json(
        {
          valid: false,
          error: 'Not authenticated',
          maxSize: 800 * 1024 * 1024, // GUEST limit
        },
        { status: 401 }
      );
    }
    
    const body: ValidateRequest = await request.json();
    const { fileSize, toolId } = body;
    
    if (!fileSize || !toolId) {
      return NextResponse.json(
        {
          valid: false,
          error: 'File size and tool ID required',
        },
        { status: 400 }
      );
    }
    
    // Validate file size against user's entitlements
    const validation = await validateFileSize(session.userId, fileSize);
    
    if (!validation.valid) {
      return NextResponse.json(
        {
          valid: false,
          error: validation.error,
          maxSize: validation.maxSize,
          tier: session.tier,
        },
        { status: 403 }
      );
    }
    
    return NextResponse.json({
      valid: true,
      maxSize: validation.maxSize,
      tier: session.tier,
    });
  } catch (error) {
    console.error('File size validation error:', error);
    return NextResponse.json(
      {
        valid: false,
        error: 'Internal server error',
      },
      { status: 500 }
    );
  }
}
