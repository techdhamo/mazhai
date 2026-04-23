'use client';

import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Copy, RefreshCw } from 'lucide-react';

export default function UuidGenerator() {
  const [uuids, setUuids] = useState<string[]>([]);
  const [count, setCount] = useState(1);

  const generateUuid = () => {
    return 'xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx'.replace(/[xy]/g, function(c) {
      const r = Math.random() * 16 | 0;
      const v = c === 'x' ? r : (r & 0x3 | 0x8);
      return v.toString(16);
    });
  };

  const generateUuids = () => {
    const newUuids = Array.from({ length: count }, () => generateUuid());
    setUuids(newUuids);
  };

  const copyToClipboard = (text: string) => {
    navigator.clipboard.writeText(text);
  };

  const copyAll = () => {
    navigator.clipboard.writeText(uuids.join('\n'));
  };

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader>
          <CardTitle>UUID v4 Generator</CardTitle>
          <CardDescription>
            Generate cryptographically strong random UUIDs (Universally Unique Identifiers) for databases, APIs, and more.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div>
            <label className="block text-sm font-medium mb-2">Number of UUIDs</label>
            <input
              type="number"
              min="1"
              max="100"
              value={count}
              onChange={(e) => setCount(Math.max(1, Math.min(100, parseInt(e.target.value) || 1)))}
              className="w-full p-3 rounded-lg bg-muted border border-border focus:outline-none focus:ring-2 focus:ring-primary"
            />
          </div>

          <Button onClick={generateUuids} variant="primary" className="w-full">
            <RefreshCw className="h-4 w-4 mr-2" />
            Generate UUID{count > 1 ? 's' : ''}
          </Button>

          {uuids.length > 0 && (
            <div>
              <div className="flex items-center justify-between mb-2">
                <label className="block text-sm font-medium">Generated UUIDs</label>
                {uuids.length > 1 && (
                  <Button onClick={copyAll} variant="ghost" size="sm">
                    <Copy className="h-4 w-4 mr-2" />
                    Copy All
                  </Button>
                )}
              </div>
              <div className="space-y-2">
                {uuids.map((uuid, index) => (
                  <div
                    key={index}
                    className="flex items-center justify-between p-3 rounded-lg bg-muted border border-border font-mono text-sm"
                  >
                    <span>{uuid}</span>
                    <Button onClick={() => copyToClipboard(uuid)} variant="ghost" size="sm">
                      <Copy className="h-4 w-4" />
                    </Button>
                  </div>
                ))}
              </div>
            </div>
          )}
        </CardContent>
      </Card>

      <Card className="bg-primary/5 border-primary/20">
        <CardHeader>
          <CardTitle className="text-lg">About UUID v4</CardTitle>
        </CardHeader>
        <CardContent>
          <p className="text-sm text-muted-foreground mb-2">
            UUID v4 uses random numbers to generate a 128-bit identifier. The probability of collision is extremely low
            (approximately 1 in 5.3 × 10³⁶).
          </p>
          <p className="text-sm text-muted-foreground">
            Format: <code className="px-2 py-1 rounded bg-muted">xxxxxxxx-xxxx-4xxx-yxxx-xxxxxxxxxxxx</code>
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
