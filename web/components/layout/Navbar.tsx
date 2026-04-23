'use client';

import Link from 'next/link';
import { useUserStore } from '@/store/useUserStore';
import { Button } from '@/components/ui/button';
import { Cloud, Menu, X } from 'lucide-react';
import { useState } from 'react';

export function Navbar() {
  const { isLoggedIn, user, tier } = useUserStore();
  const [mobileMenuOpen, setMobileMenuOpen] = useState(false);

  return (
    <nav className="sticky top-0 z-50 w-full border-b border-border bg-background/95 backdrop-blur supports-[backdrop-filter]:bg-background/60">
      <div className="container mx-auto px-4">
        <div className="flex h-16 items-center justify-between">
          {/* Logo */}
          <Link href="/" className="flex items-center gap-2 font-bold text-xl">
            <Cloud className="h-6 w-6 text-primary" />
            <span className="bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent">
              Mazhai
            </span>
          </Link>

          {/* Desktop Navigation */}
          <div className="hidden md:flex items-center gap-6">
            <Link href="/tools" className="text-sm font-medium hover:text-primary transition-colors">
              Tools
            </Link>
            <Link href="/learn" className="text-sm font-medium hover:text-primary transition-colors">
              Learn
            </Link>
            <Link href="/blog" className="text-sm font-medium hover:text-primary transition-colors">
              Blog
            </Link>
            {isLoggedIn && tier === 'PRO' && (
              <Link href="/creator-hub" className="text-sm font-medium hover:text-primary transition-colors">
                Creator Hub
              </Link>
            )}
          </div>

          {/* Auth Buttons */}
          <div className="hidden md:flex items-center gap-3">
            {isLoggedIn ? (
              <>
                <div className="flex items-center gap-2 px-3 py-1 rounded-full bg-accent text-sm">
                  <span className="font-medium">{user?.name || 'User'}</span>
                  <span className={`px-2 py-0.5 rounded-full text-xs font-bold ${
                    tier === 'PRO' ? 'bg-primary text-background' : 
                    tier === 'FREE' ? 'bg-secondary text-white' : 
                    'bg-muted text-foreground'
                  }`}>
                    {tier}
                  </span>
                </div>
                <Link href="/dashboard">
                  <Button variant="outline" size="sm">Dashboard</Button>
                </Link>
              </>
            ) : (
              <>
                <Link href="/login">
                  <Button variant="ghost" size="sm">Login</Button>
                </Link>
                <Link href="/login?signup=true">
                  <Button variant="primary" size="sm">Sign Up</Button>
                </Link>
              </>
            )}
          </div>

          {/* Mobile Menu Button */}
          <button
            className="md:hidden p-2"
            onClick={() => setMobileMenuOpen(!mobileMenuOpen)}
          >
            {mobileMenuOpen ? <X className="h-6 w-6" /> : <Menu className="h-6 w-6" />}
          </button>
        </div>

        {/* Mobile Menu */}
        {mobileMenuOpen && (
          <div className="md:hidden py-4 border-t border-border">
            <div className="flex flex-col gap-4">
              <Link href="/tools" className="text-sm font-medium hover:text-primary transition-colors">
                Tools
              </Link>
              <Link href="/learn" className="text-sm font-medium hover:text-primary transition-colors">
                Learn
              </Link>
              <Link href="/blog" className="text-sm font-medium hover:text-primary transition-colors">
                Blog
              </Link>
              {isLoggedIn && tier === 'PRO' && (
                <Link href="/creator-hub" className="text-sm font-medium hover:text-primary transition-colors">
                  Creator Hub
                </Link>
              )}
              <div className="pt-4 border-t border-border flex flex-col gap-2">
                {isLoggedIn ? (
                  <Link href="/dashboard">
                    <Button variant="outline" className="w-full">Dashboard</Button>
                  </Link>
                ) : (
                  <>
                    <Link href="/login">
                      <Button variant="ghost" className="w-full">Login</Button>
                    </Link>
                    <Link href="/login?signup=true">
                      <Button variant="primary" className="w-full">Sign Up</Button>
                    </Link>
                  </>
                )}
              </div>
            </div>
          </div>
        )}
      </div>
    </nav>
  );
}
