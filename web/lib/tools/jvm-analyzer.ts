/**
 * Loom-Ready JVM Thread Dump Analyzer
 * Analyzes Java thread dumps with focus on Virtual Threads (Project Loom)
 */

interface ThreadInfo {
  name: string;
  id: string;
  state: string;
  isVirtual: boolean;
  stackTrace: string[];
  locks: string[];
}

interface AnalysisResult {
  summary: {
    totalThreads: number;
    virtualThreads: number;
    platformThreads: number;
    deadlocks: number;
    blockedThreads: number;
  };
  threadStates: Record<string, number>;
  pinningIssues: Array<{
    threadName: string;
    reason: string;
    suggestion: string;
  }>;
  deadlocks: Array<{
    threads: string[];
    locks: string[];
  }>;
  migrationAdvice: string[];
}

export class JVMAnalyzer {
  private threads: ThreadInfo[] = [];
  private threadStates: Record<string, number> = {};

  /**
   * Parse thread dump text into structured data
   */
  private parseThreadDump(dump: string): ThreadInfo[] {
    const threads: ThreadInfo[] = [];
    const threadBlocks = dump.split(/\n(?=")/);

    for (const block of threadBlocks) {
      if (!block.trim()) continue;

      const lines = block.split('\n');
      const headerLine = lines[0];
      
      // Extract thread name
      const nameMatch = headerLine.match(/"([^"]+)"/);
      if (!nameMatch) continue;
      
      const name = nameMatch[1];
      const isVirtual = name.includes('VirtualThread') || headerLine.includes('virtual');
      
      // Extract thread ID
      const idMatch = headerLine.match(/#(\d+)/);
      const id = idMatch ? idMatch[1] : 'unknown';
      
      // Extract state
      const stateMatch = block.match(/java\.lang\.Thread\.State:\s+(\w+)/);
      const state = stateMatch ? stateMatch[1] : 'UNKNOWN';
      
      // Extract stack trace
      const stackTrace: string[] = [];
      const locks: string[] = [];
      
      for (let i = 1; i < lines.length; i++) {
        const line = lines[i].trim();
        if (line.startsWith('at ')) {
          stackTrace.push(line.substring(3));
        } else if (line.includes('waiting to lock') || line.includes('locked')) {
          const lockMatch = line.match(/<(0x[0-9a-f]+)>/);
          if (lockMatch) {
            locks.push(lockMatch[1]);
          }
        }
      }
      
      threads.push({
        name,
        id,
        state,
        isVirtual,
        stackTrace,
        locks,
      });
    }

    return threads;
  }

  /**
   * Detect virtual thread pinning issues
   */
  private detectPinning(threads: ThreadInfo[]): Array<{ threadName: string; reason: string; suggestion: string }> {
    const issues: Array<{ threadName: string; reason: string; suggestion: string }> = [];

    for (const thread of threads) {
      if (!thread.isVirtual) continue;

      // Check for synchronized blocks
      const hasSynchronized = thread.stackTrace.some(line => 
        line.includes('synchronized') || line.includes('on object monitor')
      );
      
      if (hasSynchronized) {
        issues.push({
          threadName: thread.name,
          reason: 'Pinned on synchronized block',
          suggestion: 'Replace synchronized with ReentrantLock for better virtual thread compatibility',
        });
      }

      // Check for native methods
      const hasNativeMethod = thread.stackTrace.some(line => 
        line.includes('Native Method')
      );
      
      if (hasNativeMethod && thread.state === 'RUNNABLE') {
        issues.push({
          threadName: thread.name,
          reason: 'Pinned on native method call',
          suggestion: 'Consider using async I/O or offloading to platform threads',
        });
      }

      // Check for blocking I/O
      const hasBlockingIO = thread.stackTrace.some(line =>
        line.includes('FileInputStream') || 
        line.includes('SocketInputStream') ||
        line.includes('readBytes')
      );
      
      if (hasBlockingIO) {
        issues.push({
          threadName: thread.name,
          reason: 'Blocking I/O operation detected',
          suggestion: 'Use java.nio channels or async I/O for better virtual thread performance',
        });
      }
    }

    return issues;
  }

  /**
   * Detect deadlocks
   */
  private detectDeadlocks(threads: ThreadInfo[]): Array<{ threads: string[]; locks: string[] }> {
    const deadlocks: Array<{ threads: string[]; locks: string[] }> = [];
    
    // Simple deadlock detection: find threads waiting for locks held by others
    const waitingFor: Map<string, { thread: string; lock: string }> = new Map();
    const holding: Map<string, string> = new Map();

    for (const thread of threads) {
      if (thread.state === 'BLOCKED' && thread.locks.length > 0) {
        waitingFor.set(thread.name, { thread: thread.name, lock: thread.locks[0] });
      }
      
      // In real implementation, parse "locked <address>" lines
      if (thread.locks.length > 0) {
        holding.set(thread.locks[0], thread.name);
      }
    }

    // Check for circular dependencies
    for (const [threadName, { lock }] of waitingFor) {
      const holder = holding.get(lock);
      if (holder && waitingFor.has(holder)) {
        const holderWaiting = waitingFor.get(holder);
        if (holderWaiting && holding.get(holderWaiting.lock) === threadName) {
          deadlocks.push({
            threads: [threadName, holder],
            locks: [lock, holderWaiting.lock],
          });
        }
      }
    }

    return deadlocks;
  }

  /**
   * Generate migration advice for Java 21
   */
  private generateMigrationAdvice(threads: ThreadInfo[]): string[] {
    const advice: string[] = [];
    
    const platformThreads = threads.filter(t => !t.isVirtual);
    const executorPatterns = platformThreads.filter(t => 
      t.name.includes('pool') || t.name.includes('exec')
    );

    if (executorPatterns.length > 0) {
      advice.push(
        `Found ${executorPatterns.length} thread pool threads. Consider migrating to: Executors.newVirtualThreadPerTaskExecutor()`
      );
    }

    const blockedThreads = threads.filter(t => t.state === 'BLOCKED' || t.state === 'WAITING');
    if (blockedThreads.length > threads.length * 0.3) {
      advice.push(
        `${blockedThreads.length} threads are blocked/waiting (${Math.round(blockedThreads.length / threads.length * 100)}%). Virtual threads can improve concurrency for I/O-bound workloads.`
      );
    }

    const synchronizedUsage = threads.filter(t =>
      t.stackTrace.some(line => line.includes('synchronized'))
    );
    
    if (synchronizedUsage.length > 0) {
      advice.push(
        `${synchronizedUsage.length} threads using synchronized blocks. Replace with java.util.concurrent.locks for virtual thread compatibility.`
      );
    }

    return advice;
  }

  /**
   * Main analysis function
   */
  analyze(threadDump: string): AnalysisResult {
    this.threads = this.parseThreadDump(threadDump);
    this.threadStates = {};

    // Count thread states
    for (const thread of this.threads) {
      this.threadStates[thread.state] = (this.threadStates[thread.state] || 0) + 1;
    }

    const virtualThreads = this.threads.filter(t => t.isVirtual);
    const platformThreads = this.threads.filter(t => !t.isVirtual);
    const blockedThreads = this.threads.filter(t => t.state === 'BLOCKED');
    
    const pinningIssues = this.detectPinning(this.threads);
    const deadlocks = this.detectDeadlocks(this.threads);
    const migrationAdvice = this.generateMigrationAdvice(this.threads);

    return {
      summary: {
        totalThreads: this.threads.length,
        virtualThreads: virtualThreads.length,
        platformThreads: platformThreads.length,
        deadlocks: deadlocks.length,
        blockedThreads: blockedThreads.length,
      },
      threadStates: this.threadStates,
      pinningIssues,
      deadlocks,
      migrationAdvice,
    };
  }
}
