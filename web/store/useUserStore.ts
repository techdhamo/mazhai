import { create } from 'zustand';
import { persist } from 'zustand/middleware';
import type { User, UserTier, HistoryItem, LearningProgress } from '@/types';

interface UserState {
  // Authentication
  isLoggedIn: boolean;
  user: User | null;
  tier: UserTier;
  
  // AI Quota Management
  aiQueriesRemaining: number;
  aiQueriesResetAt: number;
  
  // Tool History (Tier-based limits)
  toolHistory: HistoryItem[];
  
  // Learning Progress (FREE and PRO only)
  learningProgress: Record<string, LearningProgress>;
  
  // Gamification (PRO only)
  premiumDaysRemaining: number;
  creatorDrops: number;
  creatorLevel: number;
  
  // Actions
  login: (user: User, tier: UserTier) => void;
  logout: () => void;
  upgradeToPro: () => void;
  fetchEntitlementsFromServer: () => Promise<void>;
  
  // AI Quota Actions
  consumeAiQuery: () => boolean;
  resetAiQuota: () => void;
  
  // History Actions
  addHistory: (item: Omit<HistoryItem, 'id' | 'timestamp'>) => void;
  clearHistory: () => void;
  
  // Learning Actions
  updateLearningProgress: (tutorialId: string, progress: number) => void;
  
  // Gamification Actions
  awardDrop: (amount: number) => void;
  grantPremiumExtension: (days: number) => void;
}

const getHistoryLimit = (tier: UserTier): number => {
  switch (tier) {
    case 'GUEST': return 0;
    case 'FREE': return 10;
    case 'PRO': return 50;
  }
};

const getAiQuotaLimit = (tier: UserTier): number => {
  switch (tier) {
    case 'GUEST': return 3; // MEAF: GUEST gets 3 AI queries
    case 'FREE': return 10; // MEAF: FREE gets 10 AI queries (upgraded)
    case 'PRO': return Infinity;
  }
};

export const useUserStore = create<UserState>()(
  persist(
    (set, get) => ({
      // Initial State - MEAF enabled
      isLoggedIn: false,
      user: null,
      tier: 'GUEST', // Start as GUEST with MEAF benefits
      aiQueriesRemaining: 3, // GUEST gets 3 AI queries
      aiQueriesResetAt: Date.now() + 24 * 60 * 60 * 1000,
      toolHistory: [],
      learningProgress: {},
      premiumDaysRemaining: 0,
      creatorDrops: 0,
      creatorLevel: 1,

      // Authentication Actions
      login: (user, tier) => {
        const aiLimit = getAiQuotaLimit(tier);
        set({
          isLoggedIn: true,
          user,
          tier,
          aiQueriesRemaining: aiLimit,
          aiQueriesResetAt: Date.now() + 24 * 60 * 60 * 1000,
        });
      },

      logout: () => {
        set({
          isLoggedIn: false,
          user: null,
          tier: 'GUEST', // MEAF: logout to GUEST with benefits
          aiQueriesRemaining: 3,
          toolHistory: [],
          learningProgress: {},
          premiumDaysRemaining: 0,
          creatorDrops: 0,
          creatorLevel: 1,
        });
      },

      upgradeToPro: () => {
        set({
          tier: 'PRO',
          aiQueriesRemaining: Infinity,
        });
      },

      // Fetch entitlements from server (tamper-proof)
      fetchEntitlementsFromServer: async () => {
        try {
          const response = await fetch('/api/auth/entitlements');
          
          if (!response.ok) {
            // Not authenticated or error - don't reset tier, use current tier
            console.warn('Not authenticated, using current tier');
            return;
          }
          
          const data = await response.json();
          
          if (data.success && data.entitlements) {
            const { tier, aiQueriesPerDay } = data.entitlements;
            
            // Update store with server-validated tier
            set({
              tier,
              aiQueriesRemaining: aiQueriesPerDay === Infinity ? Infinity : aiQueriesPerDay,
            });
          }
        } catch (error) {
          console.error('Failed to fetch entitlements:', error);
          // On error, don't change tier to prevent disruption
        }
      },

      // AI Quota Management
      consumeAiQuery: () => {
        const state = get();
        
        // Check if quota needs reset (24 hours passed)
        if (Date.now() > state.aiQueriesResetAt) {
          const newLimit = getAiQuotaLimit(state.tier);
          set({
            aiQueriesRemaining: newLimit,
            aiQueriesResetAt: Date.now() + 24 * 60 * 60 * 1000,
          });
          return newLimit > 0;
        }
        
        if (state.aiQueriesRemaining > 0) {
          set({ aiQueriesRemaining: state.aiQueriesRemaining - 1 });
          return true;
        }
        
        return false;
      },

      resetAiQuota: () => {
        const tier = get().tier;
        set({
          aiQueriesRemaining: getAiQuotaLimit(tier),
          aiQueriesResetAt: Date.now() + 24 * 60 * 60 * 1000,
        });
      },

      // History Management
      addHistory: (item) => {
        const state = get();
        const limit = getHistoryLimit(state.tier);
        
        if (limit === 0) return;
        
        const newItem: HistoryItem = {
          ...item,
          id: `${Date.now()}-${Math.random().toString(36).substr(2, 9)}`,
          timestamp: Date.now(),
        };
        
        const newHistory = [newItem, ...state.toolHistory].slice(0, limit);
        set({ toolHistory: newHistory });
      },

      clearHistory: () => {
        set({ toolHistory: [] });
      },

      // Learning Progress
      updateLearningProgress: (tutorialId, progress) => {
        const state = get();
        
        if (state.tier === 'GUEST') return;
        
        set({
          learningProgress: {
            ...state.learningProgress,
            [tutorialId]: {
              tutorialId,
              progressPercentage: progress,
              lastAccessed: Date.now(),
              completed: progress >= 100,
            },
          },
        });
      },

      // Gamification
      awardDrop: (amount) => {
        const state = get();
        if (state.tier !== 'PRO') return;
        
        const newDrops = state.creatorDrops + amount;
        let newLevel = state.creatorLevel;
        
        // Level up logic: 50, 100, 200 drops
        if (newDrops >= 200 && state.creatorLevel < 4) newLevel = 4;
        else if (newDrops >= 100 && state.creatorLevel < 3) newLevel = 3;
        else if (newDrops >= 50 && state.creatorLevel < 2) newLevel = 2;
        
        set({
          creatorDrops: newDrops,
          creatorLevel: newLevel,
        });
      },

      grantPremiumExtension: (days) => {
        const state = get();
        set({
          premiumDaysRemaining: state.premiumDaysRemaining + days,
        });
      },
    }),
    {
      name: 'mazhai-user-storage',
      partialize: (state) => ({
        isLoggedIn: state.isLoggedIn,
        user: state.user,
        tier: state.tier,
        aiQueriesRemaining: state.aiQueriesRemaining,
        aiQueriesResetAt: state.aiQueriesResetAt,
        toolHistory: state.toolHistory,
        learningProgress: state.learningProgress,
        premiumDaysRemaining: state.premiumDaysRemaining,
        creatorDrops: state.creatorDrops,
        creatorLevel: state.creatorLevel,
      }),
    }
  )
);
