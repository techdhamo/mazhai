import Link from 'next/link';
import { Navbar } from '@/components/layout/Navbar';
import { Footer } from '@/components/layout/Footer';
import { GlobalSearch } from '@/components/search/GlobalSearch';
import { Button } from '@/components/ui/button';
import { Card, CardContent, CardDescription, CardHeader, CardTitle } from '@/components/ui/card';
import { Braces, Shield, Zap, Lock, Cloud, ArrowRight } from 'lucide-react';

export default function Home() {
  return (
    <>
      <Navbar />
      <main className="flex-1">
        {/* Hero Section */}
        <section className="relative overflow-hidden cyber-grid">
          <div className="container mx-auto px-4 py-24 md:py-32">
            <div className="max-w-4xl mx-auto text-center">
              <div className="inline-block mb-4 px-4 py-2 rounded-full bg-primary/10 border border-primary/20">
                <span className="text-sm font-semibold text-primary">Privacy-First Architecture</span>
              </div>
              <h1 className="text-5xl md:text-7xl font-bold mb-6 bg-gradient-to-r from-primary via-foreground to-secondary bg-clip-text text-transparent">
                Developer Tools.
                <br />Zero Servers.
              </h1>
              <p className="text-xl md:text-2xl text-muted-foreground mb-8 max-w-2xl mx-auto">
                100+ blazing-fast utilities powered by WebAssembly and local AI. Your data never leaves your device.
              </p>
              
              {/* Global Search Box */}
              <div className="mb-12">
                <GlobalSearch />
              </div>

              <div className="flex flex-col sm:flex-row gap-4 justify-center">
                <Link href="/tools">
                  <Button variant="primary" size="lg" className="w-full sm:w-auto">
                    Explore Tools <ArrowRight className="ml-2 h-4 w-4" />
                  </Button>
                </Link>
                <Link href="/login">
                  <Button variant="outline" size="lg" className="w-full sm:w-auto">
                    Sign Up Free
                  </Button>
                </Link>
              </div>
            </div>
          </div>
        </section>

        {/* Features Grid */}
        <section className="py-20 bg-muted/30">
          <div className="container mx-auto px-4">
            <h2 className="text-3xl md:text-4xl font-bold text-center mb-12">Why Mazhai?</h2>
            <div className="grid md:grid-cols-2 lg:grid-cols-4 gap-6">
              <Card>
                <CardHeader>
                  <Shield className="h-10 w-10 text-primary mb-2" />
                  <CardTitle className="text-lg">Absolute Privacy</CardTitle>
                </CardHeader>
                <CardContent>
                  <CardDescription>
                    Tools run locally using WebAssembly. Your JWTs, JSON, and code never touch our servers.
                  </CardDescription>
                </CardContent>
              </Card>
              
              <Card>
                <CardHeader>
                  <Zap className="h-10 w-10 text-primary mb-2" />
                  <CardTitle className="text-lg">Lightning Fast</CardTitle>
                </CardHeader>
                <CardContent>
                  <CardDescription>
                    Near-native C++ speeds in your browser. No network latency, instant results.
                  </CardDescription>
                </CardContent>
              </Card>
              
              <Card>
                <CardHeader>
                  <Cloud className="h-10 w-10 text-primary mb-2" />
                  <CardTitle className="text-lg">Offline Capable</CardTitle>
                </CardHeader>
                <CardContent>
                  <CardDescription>
                    Core features work without internet. Perfect for flights, trains, or secure environments.
                  </CardDescription>
                </CardContent>
              </Card>
              
              <Card>
                <CardHeader>
                  <Lock className="h-10 w-10 text-primary mb-2" />
                  <CardTitle className="text-lg">Local AI</CardTitle>
                </CardHeader>
                <CardContent>
                  <CardDescription>
                    On-device AI inference using WebGPU. Code explanations without API keys.
                  </CardDescription>
                </CardContent>
              </Card>
            </div>
          </div>
        </section>

        {/* Popular Tools */}
        <section className="py-20">
          <div className="container mx-auto px-4">
            <h2 className="text-3xl md:text-4xl font-bold text-center mb-12">Popular Tools</h2>
            <div className="grid md:grid-cols-3 gap-6 max-w-4xl mx-auto">
              <Link href="/tools/json-formatter">
                <Card className="hover:border-primary/50 transition-colors cursor-pointer">
                  <CardHeader>
                    <Braces className="h-8 w-8 text-primary mb-2" />
                    <CardTitle>JSON Formatter</CardTitle>
                    <CardDescription>Format and validate JSON instantly</CardDescription>
                  </CardHeader>
                </Card>
              </Link>
              
              <Link href="/tools/jwt-decoder">
                <Card className="hover:border-primary/50 transition-colors cursor-pointer">
                  <CardHeader>
                    <Shield className="h-8 w-8 text-primary mb-2" />
                    <CardTitle>JWT Decoder</CardTitle>
                    <CardDescription>Decode and validate JSON Web Tokens</CardDescription>
                  </CardHeader>
                </Card>
              </Link>
              
              <Link href="/tools/ai-code-explainer">
                <Card className="hover:border-primary/50 transition-colors cursor-pointer">
                  <CardHeader>
                    <Zap className="h-8 w-8 text-primary mb-2" />
                    <CardTitle>AI Code Explainer</CardTitle>
                    <CardDescription>Understand complex code with AI</CardDescription>
                  </CardHeader>
                </Card>
              </Link>
            </div>
            <div className="text-center mt-8">
              <Link href="/tools">
                <Button variant="outline">View All 100+ Tools</Button>
              </Link>
            </div>
          </div>
        </section>

        {/* CTA Section */}
        <section className="py-20 bg-primary/5 border-y border-primary/10">
          <div className="container mx-auto px-4 text-center">
            <h2 className="text-3xl md:text-4xl font-bold mb-4">Ready to get started?</h2>
            <p className="text-xl text-muted-foreground mb-8 max-w-2xl mx-auto">
              Join thousands of developers using Mazhai for privacy-first development.
            </p>
            <Link href="/login">
              <Button variant="primary" size="lg">
                Start Free Today
              </Button>
            </Link>
          </div>
        </section>
      </main>
      <Footer />
    </>
  );
}
