export interface UserEntitlements {
  userId: string;
  tier: 'GUEST' | 'FREE' | 'PRO';
  maxFileSize: number; // in bytes
  aiQueriesPerDay: number;
  historyLimit: number;
  features: {
    hashGenerator: boolean;
    piiRedactor: boolean;
    jvmAnalyzer: boolean;
    aiTools: boolean;
    tutorials: boolean;
    certifications: boolean;
  };
  expiresAt?: number; // timestamp for PRO tier expiration
  createdAt: number;
  updatedAt: number;
}

export interface EntitlementsResponse {
  success: boolean;
  entitlements?: UserEntitlements;
  error?: string;
}

export const TIER_LIMITS = {
  GUEST: {
    maxFileSize: 800 * 1024 * 1024, // 800MB
    aiQueriesPerDay: 0,
    historyLimit: 0,
    features: {
      hashGenerator: true,
      piiRedactor: false,
      jvmAnalyzer: false,
      aiTools: false,
      tutorials: false,
      certifications: false,
    },
  },
  FREE: {
    maxFileSize: 800 * 1024 * 1024, // 800MB
    aiQueriesPerDay: 5,
    historyLimit: 10,
    features: {
      hashGenerator: true,
      piiRedactor: true,
      jvmAnalyzer: true,
      aiTools: true,
      tutorials: true,
      certifications: false,
    },
  },
  PRO: {
    maxFileSize: 10 * 1024 * 1024 * 1024, // 10GB
    aiQueriesPerDay: Infinity,
    historyLimit: 50,
    features: {
      hashGenerator: true,
      piiRedactor: true,
      jvmAnalyzer: true,
      aiTools: true,
      tutorials: true,
      certifications: true,
    },
  },
} as const;
