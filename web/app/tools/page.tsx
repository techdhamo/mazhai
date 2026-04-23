'use client';

import { Navbar } from '@/components/layout/Navbar';
import { Footer } from '@/components/layout/Footer';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { toolsConfig } from '@/config/toolsConfig';
import { useUserStore } from '@/store/useUserStore';
import Link from 'next/link';
import { useState } from 'react';
import * as Icons from 'lucide-react';

const categories = ['All', 'Data', 'Crypto', 'String', 'AI', 'Web', 'Converter'];

export default function ToolsPage() {
  const { tier } = useUserStore();
  const [selectedCategory, setSelectedCategory] = useState('All');

  const filteredTools = selectedCategory === 'All' 
    ? toolsConfig 
    : toolsConfig.filter(tool => tool.category === selectedCategory);

  const getIcon = (iconName: string) => {
    const IconComponent = (Icons as any)[iconName];
    return IconComponent ? <IconComponent className="h-8 w-8 text-primary" /> : null;
  };

  return (
    <>
      <Navbar />
      <main className="flex-1 py-12">
        <div className="container mx-auto px-4">
          <div className="max-w-6xl mx-auto">
            <h1 className="text-4xl md:text-5xl font-bold mb-4">Developer Tools</h1>
            <p className="text-xl text-muted-foreground mb-8">
              100+ privacy-first utilities running locally in your browser
            </p>

            {/* Category Filter */}
            <div className="flex flex-wrap gap-2 mb-8">
              {categories.map(category => (
                <button
                  key={category}
                  onClick={() => setSelectedCategory(category)}
                  className={`px-4 py-2 rounded-full text-sm font-medium transition-colors ${
                    selectedCategory === category
                      ? 'bg-primary text-background'
                      : 'bg-accent hover:bg-accent/80'
                  }`}
                >
                  {category}
                </button>
              ))}
            </div>

            {/* Tools Grid */}
            <div className="grid md:grid-cols-2 lg:grid-cols-3 gap-6">
              {filteredTools.map(tool => {
                const tierOrder = { GUEST: 0, FREE: 1, PRO: 2 };
                const hasAccess = tierOrder[tier] >= tierOrder[tool.tier];

                return (
                  <Link key={tool.id} href={`/tools/${tool.id}`}>
                    <Card className={`h-full hover:border-primary/50 transition-colors cursor-pointer ${
                      !hasAccess ? 'opacity-60' : ''
                    }`}>
                      <CardHeader>
                        <div className="flex items-start justify-between">
                          {getIcon(tool.icon)}
                          {!hasAccess && (
                            <span className={`px-2 py-1 rounded-full text-xs font-bold ${
                              tool.tier === 'PRO' ? 'bg-primary text-background' : 'bg-secondary text-white'
                            }`}>
                              {tool.tier}
                            </span>
                          )}
                        </div>
                        <CardTitle className="mt-2">{tool.name}</CardTitle>
                        <CardDescription>{tool.description}</CardDescription>
                      </CardHeader>
                    </Card>
                  </Link>
                );
              })}
            </div>
          </div>
        </div>
      </main>
      <Footer />
    </>
  );
}
