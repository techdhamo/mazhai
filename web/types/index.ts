export type UserTier = 'GUEST' | 'FREE' | 'PRO';

export interface User {
  id: string;
  name: string;
  email: string;
  phone?: string;
}

export interface HistoryItem {
  id: string;
  toolId: string;
  toolName: string;
  timestamp: number;
  input?: string;
  output?: string;
}

export interface ToolConfig {
  id: string;
  name: string;
  description: string;
  category: 'Data' | 'Crypto' | 'String' | 'AI' | 'Web' | 'Converter';
  tier: UserTier;
  isAiTool: boolean;
  icon: string;
  keywords?: string[];
}

export interface Tutorial {
  id: string;
  title: string;
  description: string;
  category: string;
  certificationAvailable: boolean;
  estimatedMinutes: number;
}

export interface LearningProgress {
  tutorialId: string;
  progressPercentage: number;
  lastAccessed: number;
  completed: boolean;
}
