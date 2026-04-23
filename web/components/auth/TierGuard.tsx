'use client';

import { useUserStore } from '@/store/useUserStore';
import { UserTier } from '@/types';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Lock, Zap, Crown } from 'lucide-react';
import Link from 'next/link';

interface TierGuardProps {
  children: React.ReactNode;
  requiredTier: UserTier;
  isAiTool?: boolean;
  toolName?: string;
}

export function TierGuard({ children, requiredTier, isAiTool = false, toolName }: TierGuardProps) {
  const { tier, isLoggedIn, aiQueriesRemaining } = useUserStore();

  const tierOrder = { GUEST: 0, FREE: 1, PRO: 2 };
  const hasAccess = tierOrder[tier] >= tierOrder[requiredTier];

  // Check AI quota for AI tools
  if (isAiTool && hasAccess && tier !== 'PRO') {
    if (aiQueriesRemaining <= 0) {
      return (
        <div className="min-h-[60vh] flex items-center justify-center p-4">
          <Card className="max-w-md w-full border-primary/20">
            <CardHeader className="text-center">
              <div className="mx-auto mb-4 h-12 w-12 rounded-full bg-primary/10 flex items-center justify-center">
                <Zap className="h-6 w-6 text-primary" />
              </div>
              <CardTitle>AI Quota Exhausted</CardTitle>
              <CardDescription>
                You've used all {tier === 'FREE' ? '5' : '0'} free AI queries for today.
              </CardDescription>
            </CardHeader>
            <CardContent className="space-y-4">
              <div className="p-4 rounded-lg bg-accent border border-border">
                <h4 className="font-semibold mb-2 flex items-center gap-2">
                  <Crown className="h-4 w-4 text-primary" />
                  Upgrade to Pro
                </h4>
                <ul className="text-sm space-y-1 text-muted-foreground">
                  <li>• Unlimited AI queries</li>
                  <li>• Priority processing</li>
                  <li>• Advanced tools access</li>
                  <li>• Ad-free experience</li>
                </ul>
              </div>
              <Link href="/pricing" className="block">
                <Button variant="primary" className="w-full">
                  Upgrade to Pro - ₹199/mo
                </Button>
              </Link>
              <p className="text-xs text-center text-muted-foreground">
                Your quota resets in {Math.ceil((useUserStore.getState().aiQueriesResetAt - Date.now()) / (1000 * 60 * 60))} hours
              </p>
            </CardContent>
          </Card>
        </div>
      );
    }
  }

  // Tier access check
  if (!hasAccess) {
    const needsLogin = !isLoggedIn && requiredTier !== 'GUEST';
    const needsUpgrade = isLoggedIn && tier === 'FREE' && requiredTier === 'PRO';

    return (
      <div className="min-h-[60vh] flex items-center justify-center p-4">
        <Card className="max-w-md w-full border-primary/20">
          <CardHeader className="text-center">
            <div className="mx-auto mb-4 h-12 w-12 rounded-full bg-primary/10 flex items-center justify-center">
              <Lock className="h-6 w-6 text-primary" />
            </div>
            <CardTitle>
              {needsLogin ? 'Login Required' : 'Pro Feature'}
            </CardTitle>
            <CardDescription>
              {needsLogin 
                ? `Sign in to access ${toolName || 'this tool'} and 50+ other developer utilities.`
                : `Upgrade to Pro to unlock ${toolName || 'this tool'} and premium features.`
              }
            </CardDescription>
          </CardHeader>
          <CardContent className="space-y-4">
            {needsLogin ? (
              <>
                <div className="p-4 rounded-lg bg-accent border border-border">
                  <h4 className="font-semibold mb-2">Free Account Includes:</h4>
                  <ul className="text-sm space-y-1 text-muted-foreground">
                    <li>• 50+ developer tools</li>
                    <li>• 5 free AI queries/day</li>
                    <li>• Tool history tracking</li>
                    <li>• Learning progress sync</li>
                  </ul>
                </div>
                <Link href="/login" className="block">
                  <Button variant="primary" className="w-full">
                    Sign In / Sign Up
                  </Button>
                </Link>
              </>
            ) : (
              <>
                <div className="p-4 rounded-lg bg-accent border border-border">
                  <h4 className="font-semibold mb-2 flex items-center gap-2">
                    <Crown className="h-4 w-4 text-primary" />
                    Pro Features
                  </h4>
                  <ul className="text-sm space-y-1 text-muted-foreground">
                    <li>• Unlimited AI queries</li>
                    <li>• Advanced crypto tools</li>
                    <li>• Priority support</li>
                    <li>• Creator economy access</li>
                  </ul>
                </div>
                <Link href="/pricing" className="block">
                  <Button variant="primary" className="w-full">
                    Upgrade to Pro - ₹199/mo
                  </Button>
                </Link>
              </>
            )}
          </CardContent>
        </Card>
      </div>
    );
  }

  return <>{children}</>;
}
