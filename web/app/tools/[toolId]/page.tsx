import { Navbar } from '@/components/layout/Navbar';
import { Footer } from '@/components/layout/Footer';
import { TierGuard } from '@/components/auth/TierGuard';
import { getToolById } from '@/config/toolsConfig';
import { notFound } from 'next/navigation';
import dynamic from 'next/dynamic';

export default function ToolPage({ params }: { params: { toolId: string } }) {
  const tool = getToolById(params.toolId);

  if (!tool) {
    notFound();
  }

  // Dynamically import the tool component
  const ToolComponent = dynamic(() => import(`@/components/tools/${params.toolId}`), {
    loading: () => (
      <div className="flex items-center justify-center min-h-[400px]">
        <div className="text-center">
          <div className="animate-spin rounded-full h-12 w-12 border-b-2 border-primary mx-auto mb-4"></div>
          <p className="text-muted-foreground">Loading tool...</p>
        </div>
      </div>
    ),
  });

  return (
    <>
      <Navbar />
      <main className="flex-1 py-12">
        <div className="container mx-auto px-4">
          <div className="max-w-4xl mx-auto">
            <TierGuard 
              requiredTier={tool.tier} 
              isAiTool={tool.isAiTool}
              toolName={tool.name}
            >
              <ToolComponent />
            </TierGuard>
          </div>
        </div>
      </main>
      <Footer />
    </>
  );
}
