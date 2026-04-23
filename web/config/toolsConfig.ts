import type { ToolConfig } from '@/types';

export const toolsConfig: ToolConfig[] = [
  {
    id: 'json-formatter',
    name: 'JSON Formatter',
    description: 'Format and validate JSON with syntax highlighting',
    category: 'Data',
    tier: 'GUEST',
    isAiTool: false,
    icon: 'Braces',
  },
  {
    id: 'base64-encoder',
    name: 'Base64 Encoder/Decoder',
    description: 'Encode and decode Base64 strings',
    category: 'Converter',
    tier: 'GUEST',
    isAiTool: false,
    icon: 'Binary',
  },
  {
    id: 'uuid-generator',
    name: 'UUID Generator',
    description: 'Generate v4 UUIDs instantly',
    category: 'String',
    tier: 'GUEST',
    isAiTool: false,
    icon: 'Hash',
  },
  {
    id: 'jwt-decoder',
    name: 'JWT Decoder',
    description: 'Decode and validate JSON Web Tokens',
    category: 'Crypto',
    tier: 'FREE',
    isAiTool: false,
    icon: 'Key',
  },
  {
    id: 'hash-generator',
    name: 'Hash Generator',
    description: 'Generate MD5, SHA-1, SHA-256, SHA-512, SHA-3, Bcrypt, Argon2 hashes with HMAC support',
    category: 'Crypto',
    tier: 'FREE',
    isAiTool: false,
    icon: 'Shield',
    keywords: [
      'hash',
      'MD5',
      'SHA-1',
      'SHA-256',
      'SHA-512',
      'SHA-3',
      'SHA1',
      'SHA256',
      'SHA512',
      'SHA3',
      'Bcrypt',
      'Argon2',
      'HMAC',
      'checksum',
      'hash generator',
      'file hash',
      'password hash',
      'cryptographic hash',
      'message digest',
      'hash function',
      'secure hash',
      'hash calculator',
      'file integrity',
      'data verification',
      'hash algorithm',
    ],
  },
  {
    id: 'regex-tester',
    name: 'Regex Tester',
    description: 'Test regular expressions with live matching',
    category: 'String',
    tier: 'FREE',
    isAiTool: false,
    icon: 'Search',
  },
  {
    id: 'url-encoder',
    name: 'URL Encoder/Decoder',
    description: 'Encode and decode URL components',
    category: 'Web',
    tier: 'FREE',
    isAiTool: false,
    icon: 'Link',
  },
  {
    id: 'ai-code-explainer',
    name: 'AI Code Explainer',
    description: 'Understand complex code with AI explanations',
    category: 'AI',
    tier: 'FREE',
    isAiTool: true,
    icon: 'Brain',
  },
  {
    id: 'ai-sql-generator',
    name: 'AI SQL Generator',
    description: 'Generate SQL queries from natural language',
    category: 'AI',
    tier: 'FREE',
    isAiTool: true,
    icon: 'Database',
  },
  {
    id: 'rsa-keygen',
    name: 'RSA Key Generator',
    description: 'Generate RSA key pairs (2048/4096 bit)',
    category: 'Crypto',
    tier: 'PRO',
    isAiTool: false,
    icon: 'Lock',
  },
  {
    id: 'ai-tutorial-generator',
    name: 'AI Tutorial Generator',
    description: 'Generate comprehensive programming tutorials from trusted sources',
    category: 'AI',
    tier: 'FREE',
    isAiTool: true,
    icon: 'BookOpen',
  },
];

export const getToolById = (id: string): ToolConfig | undefined => {
  return toolsConfig.find(tool => tool.id === id);
};

export const getToolsByCategory = (category: string): ToolConfig[] => {
  return toolsConfig.filter(tool => tool.category === category);
};

export const getToolsByTier = (tier: 'GUEST' | 'FREE' | 'PRO'): ToolConfig[] => {
  const tierOrder = { GUEST: 0, FREE: 1, PRO: 2 };
  return toolsConfig.filter(tool => tierOrder[tool.tier] <= tierOrder[tier]);
};
