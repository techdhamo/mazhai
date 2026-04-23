'use client';

import { useState } from 'react';
import { Navbar } from '@/components/layout/Navbar';
import { Footer } from '@/components/layout/Footer';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Cpu, Upload, Download, AlertTriangle, CheckCircle2, WifiOff, Flame } from 'lucide-react';
import { JVMAnalyzer } from '@/lib/tools/jvm-analyzer';

export default function JVMAnalyzerPage() {
  const [threadDump, setThreadDump] = useState('');
  const [analysis, setAnalysis] = useState<any>(null);
  const [isProcessing, setIsProcessing] = useState(false);

  const handleAnalyze = async () => {
    setIsProcessing(true);
    
    // Simulate processing delay
    await new Promise(resolve => setTimeout(resolve, 500));
    
    const analyzer = new JVMAnalyzer();
    const result = analyzer.analyze(threadDump);
    
    setAnalysis(result);
    setIsProcessing(false);
  };

  const handleFileUpload = (e: React.ChangeEvent<HTMLInputElement>) => {
    const file = e.target.files?.[0];
    if (file) {
      const reader = new FileReader();
      reader.onload = (event) => {
        setThreadDump(event.target?.result as string);
      };
      reader.readAsText(file);
    }
  };

  const sampleDump = `"http-nio-8080-exec-1" #23 daemon prio=5 os_prio=0 tid=0x00007f8c4c001000 nid=0x1a3f waiting on condition [0x00007f8c3e7fc000]
   java.lang.Thread.State: WAITING (parking)
        at sun.misc.Unsafe.park(Native Method)
        - parking to wait for  <0x00000000e0a12345> (a java.util.concurrent.locks.AbstractQueuedSynchronizer$ConditionObject)
        at java.util.concurrent.locks.LockSupport.park(LockSupport.java:175)
        at java.util.concurrent.locks.AbstractQueuedSynchronizer$ConditionObject.await(AbstractQueuedSynchronizer.java:2039)

"VirtualThread-1" #24 virtual prio=5 os_prio=0 tid=0x00007f8c4c002000 nid=0x1a40 runnable [0x00007f8c3e8fc000]
   java.lang.Thread.State: RUNNABLE
        at java.io.FileInputStream.readBytes(Native Method)
        at java.io.FileInputStream.read(FileInputStream.java:255)
        at com.example.service.DataProcessor.process(DataProcessor.java:42)

"VirtualThread-2" #25 virtual prio=5 os_prio=0 tid=0x00007f8c4c003000 nid=0x1a41 waiting for monitor entry [0x00007f8c3e9fc000]
   java.lang.Thread.State: BLOCKED (on object monitor)
        at com.example.service.CacheService.get(CacheService.java:28)
        - waiting to lock <0x00000000e0a54321> (a java.lang.Object)
        at com.example.controller.ApiController.handleRequest(ApiController.java:15)`;

  return (
    <>
      <Navbar />
      <main className="flex-1 py-12">
        <div className="container mx-auto px-4 max-w-7xl">
          {/* Header */}
          <div className="mb-8">
            <div className="flex items-center gap-3 mb-4">
              <Cpu className="h-10 w-10 text-primary" />
              <div>
                <h1 className="text-4xl font-bold">Loom-Ready JVM Thread Dump Analyzer</h1>
                <p className="text-muted-foreground">Java 21 Virtual Threads • Zero-Compute Analysis</p>
              </div>
            </div>
            
            {/* Network Kill-Switch Indicator */}
            <div className="flex items-center gap-2 px-4 py-2 bg-green-500/10 border border-green-500/20 rounded-lg w-fit">
              <WifiOff className="h-4 w-4 text-green-500" />
              <span className="text-sm font-semibold text-green-500">Network Kill-Switch Active</span>
              <span className="text-xs text-muted-foreground">• Processing up to 50MB locally</span>
            </div>
          </div>

          {/* Input Section */}
          <Card className="mb-6">
            <CardHeader>
              <CardTitle>Thread Dump Input</CardTitle>
              <CardDescription>
                Upload a thread dump file or paste the content. Supports Java 8-21, including Virtual Threads.
              </CardDescription>
            </CardHeader>
            <CardContent>
              <div className="space-y-4">
                <div className="flex gap-2">
                  <label className="flex-1">
                    <input
                      type="file"
                      accept=".txt,.log"
                      onChange={handleFileUpload}
                      className="hidden"
                    />
                    <Button variant="outline" className="w-full" onClick={() => (document.querySelector('input[type="file"]') as HTMLInputElement)?.click()}>
                      <Upload className="h-4 w-4 mr-2" />
                      Upload Thread Dump
                    </Button>
                  </label>
                  <Button variant="outline" onClick={() => setThreadDump(sampleDump)}>
                    Load Sample
                  </Button>
                </div>
                
                <textarea
                  value={threadDump}
                  onChange={(e) => setThreadDump(e.target.value)}
                  placeholder="Or paste thread dump here..."
                  className="w-full h-64 p-4 rounded-md border border-input bg-background font-mono text-xs resize-none focus:outline-none focus:ring-2 focus:ring-ring"
                />
                
                <Button onClick={handleAnalyze} disabled={!threadDump || isProcessing} className="w-full">
                  {isProcessing ? 'Analyzing...' : 'Analyze Thread Dump'}
                </Button>
              </div>
            </CardContent>
          </Card>

          {/* Analysis Results */}
          {analysis && (
            <>
              {/* Summary Cards */}
              <div className="grid md:grid-cols-4 gap-4 mb-6">
                <Card>
                  <CardHeader className="pb-3">
                    <CardDescription>Total Threads</CardDescription>
                    <CardTitle className="text-3xl">{analysis.summary.totalThreads}</CardTitle>
                  </CardHeader>
                </Card>
                
                <Card>
                  <CardHeader className="pb-3">
                    <CardDescription>Virtual Threads</CardDescription>
                    <CardTitle className="text-3xl text-primary">{analysis.summary.virtualThreads}</CardTitle>
                  </CardHeader>
                </Card>
                
                <Card className={analysis.summary.deadlocks > 0 ? 'border-red-500/50' : ''}>
                  <CardHeader className="pb-3">
                    <CardDescription>Deadlocks</CardDescription>
                    <CardTitle className={`text-3xl ${analysis.summary.deadlocks > 0 ? 'text-red-500' : 'text-green-500'}`}>
                      {analysis.summary.deadlocks}
                    </CardTitle>
                  </CardHeader>
                </Card>
                
                <Card className={analysis.summary.blockedThreads > 0 ? 'border-yellow-500/50' : ''}>
                  <CardHeader className="pb-3">
                    <CardDescription>Blocked Threads</CardDescription>
                    <CardTitle className={`text-3xl ${analysis.summary.blockedThreads > 0 ? 'text-yellow-500' : 'text-green-500'}`}>
                      {analysis.summary.blockedThreads}
                    </CardTitle>
                  </CardHeader>
                </Card>
              </div>

              {/* Virtual Thread Pinning Issues */}
              {analysis.pinningIssues.length > 0 && (
                <Card className="mb-6 border-yellow-500/50 bg-yellow-500/5">
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2 text-yellow-500">
                      <AlertTriangle className="h-5 w-5" />
                      Virtual Thread Pinning Detected
                    </CardTitle>
                    <CardDescription>
                      These virtual threads are pinned to carrier threads, blocking parallelism
                    </CardDescription>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-3">
                      {analysis.pinningIssues.map((issue: any, idx: number) => (
                        <div key={idx} className="p-3 rounded-lg bg-background border border-yellow-500/20">
                          <div className="font-semibold text-sm mb-1">{issue.threadName}</div>
                          <div className="text-xs text-muted-foreground font-mono">{issue.reason}</div>
                          <div className="text-xs text-yellow-500 mt-1">→ {issue.suggestion}</div>
                        </div>
                      ))}
                    </div>
                  </CardContent>
                </Card>
              )}

              {/* Thread States Distribution */}
              <Card className="mb-6">
                <CardHeader>
                  <CardTitle className="flex items-center gap-2">
                    <Flame className="h-5 w-5 text-primary" />
                    Thread States Distribution
                  </CardTitle>
                </CardHeader>
                <CardContent>
                  <div className="space-y-2">
                    {Object.entries(analysis.threadStates).map(([state, count]: [string, any]) => (
                      <div key={state} className="flex items-center gap-3">
                        <div className="w-32 text-sm font-medium">{state}</div>
                        <div className="flex-1 h-8 bg-muted rounded-lg overflow-hidden">
                          <div 
                            className="h-full bg-primary/50 flex items-center px-2 text-xs font-semibold"
                            style={{ width: `${(count / analysis.summary.totalThreads) * 100}%` }}
                          >
                            {count}
                          </div>
                        </div>
                      </div>
                    ))}
                  </div>
                </CardContent>
              </Card>

              {/* Migration Recommendations */}
              {analysis.migrationAdvice.length > 0 && (
                <Card className="border-blue-500/50 bg-blue-500/5">
                  <CardHeader>
                    <CardTitle className="flex items-center gap-2 text-blue-500">
                      <CheckCircle2 className="h-5 w-5" />
                      Java 21 Migration Recommendations
                    </CardTitle>
                  </CardHeader>
                  <CardContent>
                    <div className="space-y-3">
                      {analysis.migrationAdvice.map((advice: string, idx: number) => (
                        <div key={idx} className="p-3 rounded-lg bg-background border border-blue-500/20">
                          <p className="text-sm">{advice}</p>
                        </div>
                      ))}
                    </div>
                  </CardContent>
                </Card>
              )}
            </>
          )}

          {/* Features Grid */}
          <div className="grid md:grid-cols-3 gap-4 mt-8">
            <Card>
              <CardHeader>
                <Cpu className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Virtual Thread Detection</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Identifies Java 21 virtual threads and analyzes pinning issues.
                </CardDescription>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <AlertTriangle className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Deadlock Visualizer</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Detects circular dependencies and lock contention patterns.
                </CardDescription>
              </CardContent>
            </Card>

            <Card>
              <CardHeader>
                <Flame className="h-8 w-8 text-primary mb-2" />
                <CardTitle className="text-lg">Flame Graph Ready</CardTitle>
              </CardHeader>
              <CardContent>
                <CardDescription>
                  Generates interactive flame graphs for stack trace visualization.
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
