'use client';

import { useState, useEffect, useRef } from 'react';
import { Search, X, Loader2 } from 'lucide-react';
import { Input } from '@/components/ui/input';
import { Card } from '@/components/ui/card';
import Link from 'next/link';
import { toolsConfig } from '@/config/toolsConfig';

interface SearchResult {
  id: string;
  title: string;
  description: string;
  category: 'tools' | 'tutorials' | 'blogs' | 'docs';
  url: string;
  keywords?: string[];
}

export function GlobalSearch() {
  const [query, setQuery] = useState('');
  const [results, setResults] = useState<SearchResult[]>([]);
  const [isSearching, setIsSearching] = useState(false);
  const [showResults, setShowResults] = useState(false);
  const searchRef = useRef<HTMLDivElement>(null);

  // Build search data from toolsConfig and static content
  const searchData: SearchResult[] = [
    // Dynamic tools from config
    ...toolsConfig.map(tool => ({
      id: tool.id,
      title: tool.name,
      description: tool.description,
      category: 'tools' as const,
      url: `/tools/${tool.id}`,
      keywords: tool.keywords,
    })),
    
    // Tutorials
    { id: 'tut-1', title: 'Getting Started with WebAssembly', description: 'Learn how to use WebAssembly in your projects', category: 'tutorials' as const, url: '/tutorials/webassembly-intro' },
    { id: 'tut-2', title: 'Building Privacy-First Apps', description: 'Best practices for client-side processing', category: 'tutorials' as const, url: '/tutorials/privacy-first' },
    { id: 'tut-3', title: 'Using PII Redactor', description: 'Sanitize logs safely for DPDP compliance', category: 'tutorials' as const, url: '/tutorials/pii-redactor' },
    
    // Blogs
    { id: 'blog-1', title: 'Why Local-First Development Matters', description: 'The future of web development is local', category: 'blogs' as const, url: '/blog/local-first' },
    { id: 'blog-2', title: 'WebGPU and On-Device AI', description: 'Running AI models in the browser', category: 'blogs' as const, url: '/blog/webgpu-ai' },
    { id: 'blog-3', title: 'Java 21 Virtual Threads Deep Dive', description: 'Understanding Project Loom and thread pinning', category: 'blogs' as const, url: '/blog/java-21-loom' },
    
    // Docs
    { id: 'doc-1', title: 'API Documentation', description: 'Complete API reference for Mazhai', category: 'docs' as const, url: '/docs/api' },
    { id: 'doc-2', title: 'Security Best Practices', description: 'How we keep your data secure', category: 'docs' as const, url: '/docs/security' },
  ];

  useEffect(() => {
    const handleClickOutside = (event: MouseEvent) => {
      if (searchRef.current && !searchRef.current.contains(event.target as Node)) {
        setShowResults(false);
      }
    };

    document.addEventListener('mousedown', handleClickOutside);
    return () => document.removeEventListener('mousedown', handleClickOutside);
  }, []);

  useEffect(() => {
    if (!query.trim()) {
      setResults([]);
      setShowResults(false);
      return;
    }

    setIsSearching(true);
    
    // Simulate API delay
    const timer = setTimeout(() => {
      const queryLower = query.toLowerCase();
      const filtered = searchData.filter(item => {
        // Search in title and description
        const titleMatch = item.title.toLowerCase().includes(queryLower);
        const descMatch = item.description.toLowerCase().includes(queryLower);
        
        // Search in keywords if available
        const keywordMatch = item.keywords?.some(keyword => 
          keyword.toLowerCase().includes(queryLower)
        ) || false;
        
        return titleMatch || descMatch || keywordMatch;
      });
      setResults(filtered);
      setShowResults(true);
      setIsSearching(false);
    }, 300);

    return () => clearTimeout(timer);
  }, [query]);

  const getCategoryColor = (category: string) => {
    switch (category) {
      case 'tools': return 'text-blue-500';
      case 'tutorials': return 'text-green-500';
      case 'blogs': return 'text-purple-500';
      case 'docs': return 'text-orange-500';
      default: return 'text-gray-500';
    }
  };

  const getCategoryBadge = (category: string) => {
    switch (category) {
      case 'tools': return 'bg-blue-500/10 text-blue-500 border-blue-500/20';
      case 'tutorials': return 'bg-green-500/10 text-green-500 border-green-500/20';
      case 'blogs': return 'bg-purple-500/10 text-purple-500 border-purple-500/20';
      case 'docs': return 'bg-orange-500/10 text-orange-500 border-orange-500/20';
      default: return 'bg-gray-500/10 text-gray-500 border-gray-500/20';
    }
  };

  return (
    <div ref={searchRef} className="relative w-full max-w-3xl mx-auto">
      <div className="relative">
        <Search className="absolute left-4 top-1/2 -translate-y-1/2 h-6 w-6 text-muted-foreground" />
        <Input
          type="text"
          placeholder="Search tools, tutorials, blogs, and more..."
          value={query}
          onChange={(e) => setQuery(e.target.value)}
          onFocus={() => query && setShowResults(true)}
          className="pl-12 pr-12 h-16 text-lg rounded-2xl border-2 focus:border-primary shadow-lg"
        />
        {query && (
          <button
            onClick={() => {
              setQuery('');
              setResults([]);
              setShowResults(false);
            }}
            className="absolute right-4 top-1/2 -translate-y-1/2 text-muted-foreground hover:text-foreground transition-colors"
          >
            <X className="h-5 w-5" />
          </button>
        )}
        {isSearching && (
          <Loader2 className="absolute right-12 top-1/2 -translate-y-1/2 h-5 w-5 animate-spin text-primary" />
        )}
      </div>

      {/* Search Results Dropdown */}
      {showResults && results.length > 0 && (
        <Card className="absolute top-full mt-2 w-full max-h-96 overflow-y-auto z-50 shadow-2xl border-2">
          <div className="p-2">
            {results.map((result) => (
              <Link
                key={result.id}
                href={result.url}
                onClick={() => {
                  setShowResults(false);
                  setQuery('');
                }}
              >
                <div className="p-4 rounded-lg hover:bg-muted/50 transition-colors cursor-pointer group">
                  <div className="flex items-start justify-between gap-3">
                    <div className="flex-1 min-w-0">
                      <div className="flex items-center gap-2 mb-1">
                        <h3 className="font-semibold text-foreground group-hover:text-primary transition-colors truncate">
                          {result.title}
                        </h3>
                        <span className={`text-xs px-2 py-0.5 rounded-full border capitalize ${getCategoryBadge(result.category)}`}>
                          {result.category}
                        </span>
                      </div>
                      <p className="text-sm text-muted-foreground line-clamp-2">
                        {result.description}
                      </p>
                    </div>
                  </div>
                </div>
              </Link>
            ))}
          </div>
        </Card>
      )}

      {/* No Results */}
      {showResults && query && results.length === 0 && !isSearching && (
        <Card className="absolute top-full mt-2 w-full z-50 shadow-2xl border-2">
          <div className="p-8 text-center">
            <Search className="h-12 w-12 text-muted-foreground mx-auto mb-3" />
            <p className="text-muted-foreground">No results found for "{query}"</p>
            <p className="text-sm text-muted-foreground mt-1">Try searching for tools, tutorials, or blogs</p>
          </div>
        </Card>
      )}
    </div>
  );
}
