'use client';

import { useState } from 'react';
import { Navbar } from '@/components/layout/Navbar';
import { Footer } from '@/components/layout/Footer';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Shield, Copy, Download, AlertCircle, CheckCircle2, WifiOff } from 'lucide-react';
import { PIIRedactorEngine } from '@/lib/tools/pii-redactor';

export default function PIIRedactorPage() {
  const [inputText, setInputText] = useState('');
  const [outputText, setOutputText] = useState('');
  const [detectedPII, setDetectedPII] = useState<string[]>([]);
  const [isProcessing, setIsProcessing] = useState(false);
  const [privacyCertificate, setPrivacyCertificate] = useState('');

  const handleRedact = async () => {
    setIsProcessing(true);
    
    // Simulate processing delay for UX
    await new Promise(resolve => setTimeout(resolve, 300));
    
    const engine = new PIIRedactorEngine();
    const result = engine.redact(inputText);
    
    setOutputText(result.redactedText);
    setDetectedPII(result.detectedTypes);
    setPrivacyCertificate(result.certificate);
    setIsProcessing(false);
  };

  const handleCopy = () => {
    navigator.clipboard.writeText(outputText);
  };

  const handleDownload = () => {
    const blob = new Blob([outputText], { type: 'text/plain' });
    const url = URL.createObjectURL(blob);
    const a = document.createElement('a');
    a.href = url;
    a.download = 'sanitized-output.txt';
    a.click();
    URL.revokeObjectURL(url);
  };

  const sampleData = `{
  "user": {
    "name": "Rajesh Kumar",
    "email": "rajesh.kumar@example.com",
    "phone": "+91-9876543210",
    "aadhaar": "1234-5678-9012",
    "pan": "ABCDE1234F",
    "address": "123 MG Road, Bangalore, Karnataka 560001",
    "credit_card": "4532-1234-5678-9010",
    "upi": "rajesh@paytm",
    "gstin": "29ABCDE1234F1Z5"
  },
  "transaction": {
    "amount": 15000,
    "ip_address": "192.168.1.100",
    "timestamp": "2024-03-27T18:30:00Z"
  }
}`;

  return (
    <>
      <Navbar />
      <main className="flex-1 py-12">
        <div className="container mx-auto px-4 max-w-7xl">
          {/* Header */}
          <div className="mb-8">
            <div className="flex items-center gap-3 mb-4">
              <Shield className="h-10 w-10 text-primary" />
              <div>
                <h1 className="text-4xl font-bold">Zero-Trust PII Redactor</h1>
                <p className="text-muted-foreground">DPDP Act Compliant • 100% Local Processing</p>
              </div>
            </div>
            
            {/* Network Kill-Switch Indicator */}
            <div className="flex items-center gap-2 px-4 py-2 bg-green-500/10 border border-green-500/20 rounded-lg w-fit">
              <WifiOff className="h-4 w-4 text-green-500" />
              <span className="text-sm font-semibold text-green-500">Network Kill-Switch Active</span>
              <span className="text-xs text-muted-foreground">• Zero outgoing network calls</span>
            </div>
          </div>

          <div className="grid lg:grid-cols-2 gap-6 mb-6">
            {/* Input Section */}
            <Card>
              <CardHeader>
                <CardTitle>Input (Sensitive Data)</CardTitle>
                <CardDescription>
                  Paste logs, JSON, or any text containing PII. Processing happens locally in your browser.
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <textarea
                    value={inputText}
                    onChange={(e) => setInputText(e.target.value)}
                    placeholder="Paste your sensitive data here..."
                    className="w-full h-96 p-4 rounded-md border border-input bg-background font-mono text-sm resize-none focus:outline-none focus:ring-2 focus:ring-ring"
                  />
                  <div className="flex gap-2">
                    <Button onClick={handleRedact} disabled={!inputText || isProcessing} className="flex-1">
                      {isProcessing ? 'Processing...' : 'Redact PII'}
                    </Button>
                    <Button variant="outline" onClick={() => setInputText(sampleData)}>
                      Load Sample
                    </Button>
                  </div>
                </div>
              </CardContent>
            </Card>

            {/* Output Section */}
            <Card>
              <CardHeader>
                <CardTitle>Sanitized Output</CardTitle>
                <CardDescription>
                  Safe to share on Slack, Jira, or with LLMs. Structure preserved, PII removed.
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <textarea
                    value={outputText}
                    readOnly
                    placeholder="Sanitized output will appear here..."
                    className="w-full h-96 p-4 rounded-md border border-input bg-muted/30 font-mono text-sm resize-none"
                  />
                  <div className="flex gap-2">
                    <Button onClick={handleCopy} disabled={!outputText} variant="outline" className="flex-1">
                      <Copy className="h-4 w-4 mr-2" />
                      Copy
                    </Button>
                    <Button onClick={handleDownload} disabled={!outputText} variant="outline" className="flex-1">
                      <Download className="h-4 w-4 mr-2" />
                      Download
                    </Button>
                  </div>
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Detection Report */}
          {detectedPII.length > 0 && (
            <Card className="mb-6">
              <CardHeader>
                <CardTitle className="flex items-center gap-2">
                  <CheckCircle2 className="h-5 w-5 text-green-500" />
                  Detection Report
                </CardTitle>
              </CardHeader>
              <CardContent>
                <div className="flex flex-wrap gap-2">
                  {detectedPII.map((type, idx) => (
                    <span
                      key={idx}
                      className="px-3 py-1 rounded-full bg-primary/10 text-primary text-sm font-medium border border-primary/20"
                    >
                      {type}
                    </span>
                  ))}
                </div>
              </CardContent>
            </Card>
          )}

          {/* Privacy Certificate */}
          {privacyCertificate && (
            <Card className="border-green-500/20 bg-green-500/5">
              <CardHeader>
                <CardTitle className="flex items-center gap-2 text-green-500">
                  <Shield className="h-5 w-5" />
                  Privacy Certificate
                </CardTitle>
              </CardHeader>
              <CardContent>
                <p className="text-sm text-muted-foreground font-mono whitespace-pre-wrap">
                  {privacyCertificate}
                </p>
              </CardContent>
            </Card>
          )}

          {/* Features Grid */}
          <div className="grid md:grid-cols-3 gap-4 mt-8">
            <Card>
              <CardHeader>
                <AlertCircle className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Indian PII Detection</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Aadhaar, PAN, GSTIN, UPI IDs, Indian mobile numbers, and more.
                </CardDescription>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <Shield className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Salted Hashing</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Generates unique hashes to trace users across logs without revealing identity.
                </CardDescription>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CheckCircle2 className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Structure Preserved</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  JSON/XML structure remains valid for debugging and testing.
                </CardDescription>
              </CardContent>
            </Card>
          </div>
        </div>
      </main>
      <Footer />
    </>
  );
}
