'use client';

import { useState } from 'react';
import { useRouter } from 'next/navigation';

interface LoginFormProps {
  onSuccess?: () => void;
}

export function LoginForm({ onSuccess }: LoginFormProps) {
  const router = useRouter();
  const [identifier, setIdentifier] = useState('');
  const [password, setPassword] = useState('');
  const [loading, setLoading] = useState(false);
  const [error, setError] = useState('');

  const validateIdentifier = (identifier: string) => {
    // Check if it's an email
    const emailRegex = /^[^\s@]+@[^\s@]+\.[^\s@]+$/;
    if (emailRegex.test(identifier)) return true;
    
    // Check if it's a mobile number with country code
    const mobileRegex = /^\+\d{1,4}\d{6,15}$/;
    if (mobileRegex.test(identifier)) return true;
    
    return false;
  };

  const handleSubmit = async (e: React.FormEvent) => {
    e.preventDefault();
    setLoading(true);
    setError('');

    if (!validateIdentifier(identifier)) {
      setError('Please enter a valid email or mobile number (with country code, e.g., +1234567890)');
      setLoading(false);
      return;
    }

    try {
      const response = await fetch('http://localhost:18080/api/auth/login', {
        method: 'POST',
        headers: { 'Content-Type': 'application/json' },
        body: JSON.stringify({ identifier, password }),
      });

      const data = await response.json();

      if (data.success) {
        localStorage.setItem('accessToken', data.accessToken);
        localStorage.setItem('refreshToken', data.refreshToken);
        localStorage.setItem('user', JSON.stringify(data.user));
        
        onSuccess?.();
        router.push('/dashboard');
      } else {
        setError(data.message || 'Login failed');
      }
    } catch (err) {
      setError('Network error. Please try again.');
    } finally {
      setLoading(false);
    }
  };

  return (
    <form onSubmit={handleSubmit} className="space-y-4 w-full max-w-md">
      <div>
        <label htmlFor="identifier" className="block text-sm font-medium mb-2 text-foreground">
          Email or Mobile
        </label>
        <input
          id="identifier"
          type="text"
          value={identifier}
          onChange={(e) => setIdentifier(e.target.value)}
          className="w-full px-4 py-2 bg-card border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary text-foreground placeholder-muted-foreground"
          placeholder="email@example.com or +1234567890"
          pattern="([^\s@]+@[^\s@]+\.[^\s@]+)|(\+\d{1,4}\d{6,15})"
          title="Enter email or mobile number with country code (e.g., +1234567890)"
          required
        />
        <p className="text-xs text-muted-foreground mt-1">
          Use email or mobile number in international format (e.g., +1234567890)
        </p>
      </div>

      <div>
        <label htmlFor="password" className="block text-sm font-medium mb-2 text-foreground">
          Password
        </label>
        <input
          id="password"
          type="password"
          value={password}
          onChange={(e) => setPassword(e.target.value)}
          className="w-full px-4 py-2 bg-card border border-border rounded-lg focus:ring-2 focus:ring-primary focus:border-primary text-foreground placeholder-muted-foreground"
          placeholder="••••••••"
          required
        />
      </div>

      {error && (
        <div className="p-3 bg-destructive/10 border border-destructive/20 rounded-lg text-destructive text-sm">
          {error}
        </div>
      )}

      <button
        type="submit"
        disabled={loading}
        className="w-full bg-primary text-background py-2 px-4 rounded-lg hover:bg-primary/90 disabled:opacity-50 font-medium"
      >
        {loading ? 'Signing in...' : 'Sign In'}
      </button>
    </form>
  );
}
