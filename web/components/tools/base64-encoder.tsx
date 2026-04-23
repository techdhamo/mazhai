'use client';

import { useState } from 'react';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Copy, ArrowLeftRight } from 'lucide-react';
import { useUserStore } from '@/store/useUserStore';

export default function Base64Encoder() {
  const [input, setInput] = useState('');
  const [output, setOutput] = useState('');
  const [mode, setMode] = useState<'encode' | 'decode'>('encode');
  const { addHistory } = useUserStore();

  const encode = () => {
    try {
      const encoded = btoa(input);
      setOutput(encoded);
      
      addHistory({
        toolId: 'base64-encoder',
        toolName: 'Base64 Encoder',
        input: input.substring(0, 100),
        output: encoded.substring(0, 100),
      });
    } catch (e) {
      setOutput('Error: Invalid input for encoding');
    }
  };

  const decode = () => {
    try {
      const decoded = atob(input);
      setOutput(decoded);
      
      addHistory({
        toolId: 'base64-encoder',
        toolName: 'Base64 Decoder',
        input: input.substring(0, 100),
        output: decoded.substring(0, 100),
      });
    } catch (e) {
      setOutput('Error: Invalid Base64 string');
    }
  };

  const handleProcess = () => {
    if (mode === 'encode') {
      encode();
    } else {
      decode();
    }
  };

  const toggleMode = () => {
    setMode(mode === 'encode' ? 'decode' : 'encode');
    setInput(output);
    setOutput(input);
  };

  const copyToClipboard = () => {
    navigator.clipboard.writeText(output);
  };

  return (
    <div className="space-y-6">
      <Card>
        <CardHeader>
          <CardTitle>Base64 Encoder/Decoder</CardTitle>
          <CardDescription>
            Encode text to Base64 or decode Base64 strings. Commonly used for data transmission and storage.
          </CardDescription>
        </CardHeader>
        <CardContent className="space-y-4">
          <div className="flex items-center gap-4 p-4 rounded-lg bg-accent">
            <span className={`font-semibold ${mode === 'encode' ? 'text-primary' : 'text-muted-foreground'}`}>
              Encode
            </span>
            <Button onClick={toggleMode} variant="ghost" size="sm">
              <ArrowLeftRight className="h-4 w-4" />
            </Button>
            <span className={`font-semibold ${mode === 'decode' ? 'text-primary' : 'text-muted-foreground'}`}>
              Decode
            </span>
          </div>

          <div>
            <label className="block text-sm font-medium mb-2">
              {mode === 'encode' ? 'Text to Encode' : 'Base64 to Decode'}
            </label>
            <textarea
              value={input}
              onChange={(e) => setInput(e.target.value)}
              placeholder={mode === 'encode' ? 'Enter text here...' : 'Enter Base64 string...'}
              className="w-full h-32 p-4 rounded-lg bg-muted border border-border font-mono text-sm resize-none focus:outline-none focus:ring-2 focus:ring-primary"
            />
          </div>

          <Button onClick={handleProcess} variant="primary" className="w-full">
            {mode === 'encode' ? 'Encode to Base64' : 'Decode from Base64'}
          </Button>

          {output && (
            <div>
              <div className="flex items-center justify-between mb-2">
                <label className="block text-sm font-medium">
                  {mode === 'encode' ? 'Base64 Output' : 'Decoded Text'}
                </label>
                <Button onClick={copyToClipboard} variant="ghost" size="sm">
                  <Copy className="h-4 w-4 mr-2" />
                  Copy
                </Button>
              </div>
              <div className="w-full p-4 rounded-lg bg-muted border border-border font-mono text-sm break-all">
                {output}
              </div>
            </div>
          )}
        </CardContent>
      </Card>

      <Card className="bg-primary/5 border-primary/20">
        <CardHeader>
          <CardTitle className="text-lg">What is Base64?</CardTitle>
        </CardHeader>
        <CardContent>
          <p className="text-sm text-muted-foreground">
            Base64 is a binary-to-text encoding scheme that represents binary data in ASCII format.
            It's commonly used in email attachments, data URLs, and API authentication tokens.
          </p>
        </CardContent>
      </Card>
    </div>
  );
}
