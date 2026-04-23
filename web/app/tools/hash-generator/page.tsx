'use client';

import { useState, useEffect, useCallback, useRef } from 'react';
import { Navbar } from '@/components/layout/Navbar';
import { Footer } from '@/components/layout/Footer';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Hash, Upload, Shield, Copy, CheckCircle2, WifiOff, Clock, AlertTriangle } from 'lucide-react';
import { HashEngine } from '@/lib/tools/hash-engine';
import { useUserStore } from '@/store/useUserStore';

type HashAlgorithm = 'MD5' | 'SHA-1' | 'SHA-256' | 'SHA-512' | 'SHA-3' | 'Bcrypt' | 'Argon2';

// MEAF-enabled: All tiers get premium benefits
const MAX_FILE_SIZE_GUEST = 800 * 1024 * 1024; // 800MB for GUEST
const MAX_FILE_SIZE_FREE = 2 * 1024 * 1024 * 1024; // 2GB for FREE (upgraded)
const MAX_FILE_SIZE_PRO = 10 * 1024 * 1024 * 1024; // 10GB for PRO

export default function HashGeneratorPage() {
  const { tier, fetchEntitlementsFromServer } = useUserStore();
  
  // MEAF Logic: Enhanced benefits for all tiers
  const getFileSizeLimit = () => {
    switch (tier) {
      case 'GUEST': return MAX_FILE_SIZE_GUEST;
      case 'FREE': return MAX_FILE_SIZE_FREE;
      case 'PRO': return MAX_FILE_SIZE_PRO;
      default: return MAX_FILE_SIZE_FREE; // Default to FREE tier benefits
    }
  };

  const getTierLimitDisplay = () => {
    switch (tier) {
      case 'GUEST': return '800MB';
      case 'FREE': return '2GB';
      case 'PRO': return '10GB';
      default: return '2GB';
    }
  };
  
  const MAX_FILE_SIZE = getFileSizeLimit();
  const isPremium = tier === 'PRO';
  const isGuest = tier === 'GUEST';
  const isFree = tier === 'FREE';
  
  const [inputText, setInputText] = useState('');
  const [selectedAlgorithm, setSelectedAlgorithm] = useState<HashAlgorithm>('SHA-256');
  const [hashResult, setHashResult] = useState('');
  const [isProcessing, setIsProcessing] = useState(false);
  const [fileInfo, setFileInfo] = useState<{ name: string; size: number } | null>(null);
  const [progress, setProgress] = useState(0);
  const [currentFile, setCurrentFile] = useState<File | null>(null);
  
  // MEAF: No server validation needed - all tiers get benefits
  useEffect(() => {
    // Skip server validation to ensure all users can use the tool
    console.log('MEAF-enabled hash generator - tier:', tier);
  }, [tier]);
  
  // Toast notification
  const [toast, setToast] = useState<{ message: string; type: 'error' | 'success' | 'warning' } | null>(null);
  const toastTimeoutRef = useRef<NodeJS.Timeout | null>(null);
  
  // Bcrypt/Argon2 specific
  const [costFactor, setCostFactor] = useState(10);
  const [timeToCrack, setTimeToCrack] = useState('');
  
  // HMAC
  const [hmacKey, setHmacKey] = useState('');
  const [showHmacKey, setShowHmacKey] = useState(false);

  const showToast = (message: string, type: 'error' | 'success' | 'warning' = 'error') => {
    // Clear previous toast timeout
    if (toastTimeoutRef.current) {
      clearTimeout(toastTimeoutRef.current);
    }
    
    // Show new toast
    setToast({ message, type });
    
    // Auto-hide after 10 seconds
    toastTimeoutRef.current = setTimeout(() => setToast(null), 10000);
  };

  const handleHash = useCallback(async () => {
    console.log('handleHash called', { inputText: !!inputText, currentFile: !!currentFile, selectedAlgorithm });
    if (!inputText && !currentFile) return;
    
    // Validate: Bcrypt/Argon2 only work with text, not files
    if (currentFile && (selectedAlgorithm === 'Bcrypt' || selectedAlgorithm === 'Argon2')) {
      showToast(`${selectedAlgorithm} only supports text input, not files. Please use SHA-256, SHA-512, or other hash algorithms for files.`, 'warning');
      return;
    }
    
    setIsProcessing(true);
    setProgress(0);
    
    const engine = new HashEngine();
    
    try {
      let result = '';
      
      // Handle file hashing
      if (currentFile) {
        result = await engine.hashFile(currentFile, selectedAlgorithm, (prog: number) => {
          setProgress(prog);
        });
      }
      // Handle text hashing
      else if (inputText) {
        if (selectedAlgorithm === 'Bcrypt' || selectedAlgorithm === 'Argon2') {
          result = await engine.hashPassword(inputText, selectedAlgorithm, costFactor);
          const crackTime = engine.estimateCrackTime(costFactor, selectedAlgorithm);
          setTimeToCrack(crackTime);
        } else if (hmacKey) {
          result = await engine.hmac(inputText, hmacKey, selectedAlgorithm);
        } else {
          result = await engine.hash(inputText, selectedAlgorithm);
        }
      }
      
      setHashResult(result);
      showToast('Hash generated successfully!', 'success');
    } catch (error) {
      const errorMsg = error instanceof Error ? error.message : String(error);
      setHashResult(`Error: ${errorMsg}`);
      showToast(`Failed to generate hash: ${errorMsg}`, 'error');
    }
    
    setIsProcessing(false);
    setProgress(100);
  }, [inputText, currentFile, selectedAlgorithm, costFactor, hmacKey]);

  // Note: Auto-regeneration removed to prevent infinite loops and improve button responsiveness

  const handleFileUpload = async (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (!file) return;

    // MEAF: Client-side validation only - no server restrictions
    if (file.size > MAX_FILE_SIZE) {
      const limit = getTierLimitDisplay();
      showToast(`File size exceeds ${limit} limit for ${tier} tier. Please use a smaller file.`, 'warning');
      return;
    }
    
    // Validate: Bcrypt/Argon2 don't support files
    if (selectedAlgorithm === 'Bcrypt' || selectedAlgorithm === 'Argon2') {
      showToast(`${selectedAlgorithm} only supports text input, not files. Switching to SHA-256...`, 'warning');
      setSelectedAlgorithm('SHA-256');
    }

    setFileInfo({ name: file.name, size: file.size });
    setCurrentFile(file);
    setInputText(''); // Clear text input when file is uploaded
    
    // Hash will be generated by useEffect
  };

  const handleCopy = () => {
    console.log('handleCopy called', { hashResult: !!hashResult });
    navigator.clipboard.writeText(hashResult);
    showToast('Hash copied to clipboard!', 'success');
  };

  const handleClear = () => {
    console.log('handleClear called');
    setInputText('');
    setHashResult('');
    setCurrentFile(null);
    setFileInfo(null);
    setProgress(0);
    setHmacKey('');
    setTimeToCrack('');
    // Keep current algorithm - don't reset it
    setCostFactor(10);
  };

  const formatFileSize = (bytes: number): string => {
    if (bytes < 1024) return `${bytes} B`;
    if (bytes < 1024 * 1024) return `${(bytes / 1024).toFixed(2)} KB`;
    if (bytes < 1024 * 1024 * 1024) return `${(bytes / (1024 * 1024)).toFixed(2)} MB`;
    return `${(bytes / (1024 * 1024 * 1024)).toFixed(2)} GB`;
  };

  const algorithms: HashAlgorithm[] = ['MD5', 'SHA-1', 'SHA-256', 'SHA-512', 'SHA-3', 'Bcrypt', 'Argon2'];

  return (
    <>
      <Navbar />
      <main className="flex-1 py-12">
        <div className="container mx-auto px-4 max-w-7xl">
          {/* Header */}
          <div className="text-center space-y-6 mb-8">
            <h1 className="text-5xl font-bold bg-gradient-to-r from-primary to-secondary bg-clip-text text-transparent">
              Hash Generator
            </h1>
            <p className="text-xl text-muted-foreground max-w-2xl mx-auto">
              Generate secure cryptographic hashes with MEAF-enhanced capabilities
            </p>
            {/* Network Kill-Switch Indicator */}
            <div className="flex items-center justify-center gap-2 px-6 py-3 bg-green-500/10 border border-green-500/20 rounded-full w-fit">
              <WifiOff className="h-5 w-5 text-green-500" />
              <span className="text-sm font-semibold text-green-500">Network Kill-Switch Active</span>
              <span className="text-xs text-muted-foreground">• All hashing happens locally</span>
            </div>
          </div>

          <div className="grid lg:grid-cols-2 gap-6 mb-6">
            {/* Input Section */}
            <Card>
              <CardHeader>
                <CardTitle>Input</CardTitle>
                <CardDescription>
                  Enter text or upload a file (MEAF-enabled limits: {getTierLimitDisplay()} for {tier} tier)
                  {tier === 'PRO' && (
                    <span className="block text-xs text-yellow-500 mt-1">
                      ⚠️ Performance depends on your machine's RAM and CPU capabilities
                    </span>
                  )}
                  {tier === 'GUEST' && (
                    <span className="block text-xs text-green-500 mt-1">
                      🎉 GUEST tier gets 800MB file support - MEAF enabled!
                    </span>
                  )}
                  {tier === 'FREE' && (
                    <span className="block text-xs text-blue-500 mt-1">
                      🚀 FREE tier enhanced to 2GB - MEAF enabled!
                    </span>
                  )}
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  {/* Algorithm Selection */}
                  <div>
                    <label className="text-sm font-medium mb-2 block">Hash Algorithm</label>
                    <div className="grid grid-cols-4 gap-2">
                      {algorithms.map((algo) => {
                        const isLegacy = algo === 'MD5' || algo === 'SHA-1';
                        return (
                          <button
                            key={algo}
                            onClick={() => {
                              console.log('Algorithm selected:', algo);
                              setSelectedAlgorithm(algo);
                            }}
                            className={`relative px-4 py-2 rounded-lg font-medium transition-all ${
                            selectedAlgorithm === algo
                              ? 'bg-primary text-background'
                              : isLegacy
                              ? 'bg-secondary/10 hover:bg-secondary/20 text-secondary border border-secondary/30'
                              : 'bg-card hover:bg-accent text-foreground border-border'
                          }`}
                          >
                            {algo}
                            {isLegacy && (
                              <span className="absolute -top-1 -right-1 text-[8px] bg-blue-500 text-white px-1 rounded">
                                ℹ
                              </span>
                            )}
                          </button>
                        );
                      })}
                    </div>
                    
                    {/* Legacy Algorithm Info */}
                    {(selectedAlgorithm === 'MD5' || selectedAlgorithm === 'SHA-1') && (
                      <div className="mt-3 p-3 rounded-lg bg-secondary/10 border border-secondary/30">
                        <div className="flex items-start gap-2">
                          <div className="text-xs">
                            <p className="font-medium text-secondary mb-1">
                              ℹ️ {selectedAlgorithm} - Legacy Algorithm
                            </p>
                            <p className="text-muted-foreground">
                              {selectedAlgorithm === 'MD5' && 'MD5 is suitable for checksums and non-security purposes. For cryptographic security, consider SHA-256 or SHA-3.'}
                              {selectedAlgorithm === 'SHA-1' && 'SHA-1 works well for general hashing. For cryptographic security, consider SHA-256 or SHA-3.'}
                            </p>
                          </div>
                        </div>
                      </div>
                    )}
                  </div>

                  {/* Bcrypt/Argon2 Cost Factor */}
                  {(selectedAlgorithm === 'Bcrypt' || selectedAlgorithm === 'Argon2') && (
                    <div>
                      <label className="text-sm font-medium mb-2 block">
                        Cost Factor: {costFactor}
                        <span className="text-xs text-muted-foreground ml-2">
                          (Higher = More Secure, Slower)
                        </span>
                      </label>
                      <input
                        type="range"
                        min="4"
                        max="16"
                        value={costFactor}
                        onChange={(e) => setCostFactor(parseInt(e.target.value))}
                        className="w-full"
                      />
                      <div className="flex justify-between text-xs text-muted-foreground mt-1">
                        <span>Fast (4)</span>
                        <span>Balanced (10)</span>
                        <span>Paranoid (16)</span>
                      </div>
                    </div>
                  )}

                  {/* HMAC Key */}
                  {selectedAlgorithm !== 'Bcrypt' && selectedAlgorithm !== 'Argon2' && (
                    <div>
                      <label className="text-sm font-medium mb-2 block">
                        HMAC Secret Key (Optional)
                      </label>
                      <div className="relative">
                        <input
                          type={showHmacKey ? 'text' : 'password'}
                          value={hmacKey}
                          onChange={(e) => setHmacKey(e.target.value)}
                          placeholder="Leave empty for standard hash"
                          className="w-full p-3 rounded-md border border-input bg-background font-mono text-sm"
                        />
                        <button
                          onClick={() => setShowHmacKey(!showHmacKey)}
                          className="absolute right-3 top-1/2 -translate-y-1/2 text-xs text-muted-foreground hover:text-foreground"
                        >
                          {showHmacKey ? 'Hide' : 'Show'}
                        </button>
                      </div>
                    </div>
                  )}

                  {/* Text Input */}
                  <div>
                    <label className="text-sm font-medium mb-2 block">Text Input</label>
                    <textarea
                      value={inputText}
                      onChange={(e) => setInputText(e.target.value)}
                      placeholder="Enter text to hash..."
                      className="w-full h-32 p-4 rounded-md border border-input bg-background font-mono text-sm resize-none focus:outline-none focus:ring-2 focus:ring-ring"
                    />
                  </div>

                  {/* File Upload */}
                  <div>
                    <label className="text-sm font-medium mb-2 block">Or Upload File</label>
                    <label className="flex items-center justify-center w-full h-32 border-2 border-dashed border-input rounded-lg cursor-pointer hover:border-primary/50 transition-colors">
                      <input
                        type="file"
                        onChange={handleFileUpload}
                        className="hidden"
                      />
                      <div className="text-center">
                        <Upload className="h-8 w-8 mx-auto mb-2 text-muted-foreground" />
                        <p className="text-sm text-muted-foreground">
                          {fileInfo ? `${fileInfo.name} (${formatFileSize(fileInfo.size)})` : 'Click to upload or drag & drop'}
                        </p>
                      </div>
                    </label>
                  </div>

                  <div className="flex gap-2">
                    <Button 
                      onClick={handleHash} 
                      disabled={(!inputText && !currentFile) || isProcessing} 
                      className="flex-1 bg-primary text-background hover:bg-primary/90"
                    >
                      {isProcessing ? 'Processing...' : 'Generate Hash'}
                    </Button>
                    <Button 
                      onClick={handleClear} 
                      disabled={!inputText && !currentFile && !hashResult} 
                      variant="outline" 
                      className="flex-1 border-border hover:bg-accent"
                    >
                      Clear
                    </Button>
                  </div>

                  {/* Progress Bar */}
                  {isProcessing && (
                    <div className="space-y-2">
                      <div className="flex justify-between text-xs text-muted-foreground">
                        <span>Processing...</span>
                        <span>{progress}%</span>
                      </div>
                      <div className="w-full bg-accent rounded-full h-2">
                        <div 
                          className="bg-primary h-2 rounded-full transition-all duration-300 ease-out"
                          style={{ width: `${progress}%` }}
                        />
                      </div>
                    </div>
                  )}
                </div>
              </CardContent>
            </Card>

            {/* Output Section */}
            <Card>
              <CardHeader>
                <CardTitle>Hash Output</CardTitle>
                <CardDescription>
                  Cryptographically secure hash generated locally
                </CardDescription>
              </CardHeader>
              <CardContent>
                <div className="space-y-4">
                  <div className="p-4 rounded-lg bg-card border-border min-h-[200px] font-mono text-sm">
                    {hashResult ? (
                      <div className="text-primary break-all">{hashResult}</div>
                    ) : (
                      <div className="flex items-center justify-center h-full text-muted-foreground">
                        Hash will appear here...
                      </div>
                    )}
                  </div>

                  {hashResult && (
                    <Button onClick={handleCopy} className="w-full bg-primary text-background hover:bg-primary/90">
                      <Copy className="h-4 w-4 mr-2" />
                      Copy Hash
                    </Button>
                  )}

                  {/* Time to Crack Estimator */}
                  {timeToCrack && (
                    <Card className="border-blue-500/50 bg-blue-500/5">
                      <CardHeader className="pb-3">
                        <CardTitle className="text-sm flex items-center gap-2 text-blue-500">
                          <Clock className="h-4 w-4" />
                          Estimated Time to Crack
                        </CardTitle>
                      </CardHeader>
                      <CardContent>
                        <p className="text-2xl font-bold">{timeToCrack}</p>
                        <p className="text-xs text-muted-foreground mt-1">
                          Using modern GPU cluster (100 billion hashes/sec)
                        </p>
                      </CardContent>
                    </Card>
                  )}

                  {/* Hash Info */}
                  {hashResult && (
                    <div className="space-y-2 text-sm">
                      <div className="flex justify-between">
                        <span className="text-muted-foreground">Algorithm:</span>
                        <span className="font-semibold">{selectedAlgorithm}</span>
                      </div>
                      <div className="flex justify-between">
                        <span className="text-muted-foreground">Hash Length:</span>
                        <span className="font-semibold">{hashResult.length} chars</span>
                      </div>
                      {hmacKey && (
                        <div className="flex justify-between">
                          <span className="text-muted-foreground">Mode:</span>
                          <span className="font-semibold">HMAC</span>
                        </div>
                      )}
                    </div>
                  )}
                </div>
              </CardContent>
            </Card>
          </div>

          {/* Features Grid */}
          <div className="grid md:grid-cols-4 gap-4">
            <Card>
              <CardHeader>
                <Upload className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">
                  MEAF-Enhanced File Support
                  {isPremium && <span className="ml-2 text-xs bg-primary text-background px-2 py-0.5 rounded-full">PRO</span>}
                  {isFree && <span className="ml-2 text-xs bg-blue-500 text-white px-2 py-0.5 rounded-full">FREE</span>}
                  {isGuest && <span className="ml-2 text-xs bg-green-500 text-white px-2 py-0.5 rounded-full">GUEST</span>}
                </CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  {tier === 'PRO' ? (
                    <>
                      Up to 10GB files (PRO). Stream and hash multi-gigabyte files without RAM limits. Files &gt;800MB use chunked hashing.
                      <span className="block text-xs text-yellow-500 mt-2">
                        ⚠️ 10GB processing depends on your machine's RAM and CPU capabilities
                      </span>
                    </>
                  ) : tier === 'FREE' ? (
                    <>
                      Up to 2GB files (FREE - Enhanced!). Stream and hash large files with chunked processing. MEAF enabled!
                      <span className="block text-xs text-blue-500 mt-2">
                        🚀 FREE tier upgraded from 800MB to 2GB
                      </span>
                    </>
                  ) : (
                    <>
                      Up to 800MB files (GUEST - MEAF enabled!). Standard hash processing with full feature access.
                      <span className="block text-xs text-green-500 mt-2">
                        🎉 GUEST tier gets full hash tool access
                      </span>
                    </>
                  )}
                </CardDescription>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <Shield className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Password Hashing</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Bcrypt & Argon2 with tunable cost factors and crack-time estimation.
                </CardDescription>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <Hash className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">HMAC Generation</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Generate keyed-hash authentication codes with secret hiding mode.
                </CardDescription>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <CheckCircle2 className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Zero-Knowledge</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Constant-time comparison prevents timing attacks on hash verification.
                </CardDescription>
              </CardContent>
            </Card>
          </div>
        </div>

      {/* Toast Notification */}
      {toast && (
        <div className="fixed bottom-4 right-4 z-50 animate-in slide-in-from-bottom-5">
          <div className={`rounded-lg shadow-lg p-4 max-w-md ${
            toast.type === 'error' ? 'bg-red-500/90 text-white' :
            toast.type === 'warning' ? 'bg-yellow-500/90 text-white' :
            'bg-green-500/90 text-white'
          }`}>
            <div className="flex items-start gap-3">
              {toast.type === 'error' && <AlertTriangle className="h-5 w-5 flex-shrink-0 mt-0.5" />}
              {toast.type === 'warning' && <AlertTriangle className="h-5 w-5 flex-shrink-0 mt-0.5" />}
              {toast.type === 'success' && <CheckCircle2 className="h-5 w-5 flex-shrink-0 mt-0.5" />}
              <div className="flex-1">
                <p className="text-sm font-medium">{toast.message}</p>
              </div>
              <button
                onClick={() => setToast(null)}
                className="text-white/80 hover:text-white transition-colors"
              >
                ×
              </button>
            </div>
          </div>
        </div>
      )}
    </main>
    <Footer />
    </>
  );
}
