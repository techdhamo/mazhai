🚀 Master Prompt: Scaffold Mazhai.org Next.js App

Context:
You are an expert Full-Stack Architect specializing in Next.js 14, Tailwind CSS, and enterprise SaaS applications. I am building mazhai.org, a high-traffic developer tool hub offering 100+ utilities and AI tools.

Please read the provided context and execution plan, then execute Phase 1 and Phase 2 of the project setup based on the strict User Tiering logic (Guest vs. Free vs. Pro).

Directives:

Initialize the Project:

Create a Next.js 14 App Router project with TypeScript.

Install tailwind-merge, clsx, lucide-react, framer-motion, and zustand.

Initialize shadcn/ui with a dark mode default theme. Set the primary accent color to a neon green (e.g., #deff9a).

Folder Structure Setup:
Create the following directory structure inside /app:

/app/(marketing)/page.tsx (Landing page)

/app/(marketing)/blog/page.tsx

/app/(app)/tools/page.tsx (Tool grid)

/app/(app)/tools/[toolId]/page.tsx (Dynamic tool renderer)

/app/(app)/dashboard/page.tsx

Implement the User Tiering State (Zustand):

Create a store/useUserStore.ts utilizing Zustand.

Define the state interface:

tier: 'GUEST' | 'FREE' | 'PRO'

aiQueriesRemaining: number (Default 0 for GUEST, 5 for FREE, Infinity for PRO).

Actions to login(), upgradeToPro(), and decrementAiQuery().

Implement Tier Guard Components:

Create a /components/auth/TierGuard.tsx component.

It should accept props: requiredTier and isAiTool.

Logic: If a GUEST tries to view a FREE tool, render a "Login Required" UI overlay instead of the tool. If a FREE user tries to use an AI tool but aiQueriesRemaining === 0, render an "Upgrade to Pro" paywall overlay.

Mock the Tool Registry:

Create config/tools.ts. Export an array of tool objects (e.g., id, name, description, requiredTier, isAiTool). Include 3 GUEST tools, 2 FREE tools, and 1 PRO tool as mock data.

Output Requirements:
Execute the terminal commands to set up the app, then provide the exact code for useUserStore.ts, TierGuard.tsx, and the dynamic [toolId]/page.tsx page to prove the tier routing logic works. Do not use generic placeholders; write production-grade, highly styled Tailwind code.
🚀 Master Prompt: Scaffold Mazhai.org Next.js Ecosystem

Context:
You are an expert Full-Stack Architect specializing in Next.js 14, Tailwind CSS, and enterprise SaaS applications. I am building mazhai.org, a high-traffic developer ecosystem consisting of three core pillars:

The Tool Hub: 100+ developer utilities and AI tools.

The Learning Hub: Programming tutorials, AI-assisted learning tracks, and 3-year certifications.

The Creator Economy: A "Drops" based reward system for premium users who author technical blogs.

Please read the provided context and execute Phase 1 and Phase 2 of the project setup based on our strict User Tiering, Accessibility, and Gamification logic.

Directives:

Initialize the Project:

Create a Next.js 14 App Router project with TypeScript.

Install tailwind-merge, clsx, lucide-react, framer-motion, and zustand.

Initialize shadcn/ui with a dark mode default theme. Set the primary accent color to a neon green (e.g., #deff9a).

Folder Structure Setup:
Create the following directory structure inside /app:

/app/(marketing)/page.tsx (Landing page)

/app/(marketing)/blog/page.tsx (Public Blog Feed)

/app/(app)/tools/page.tsx (Tool grid)

/app/(app)/tools/[toolId]/page.tsx (Dynamic tool renderer)

/app/(app)/learn/page.tsx (Tutorials & Learning Tracks)

/app/(app)/learn/certifications/page.tsx (Premium Certification Portal)

/app/(app)/creator-hub/page.tsx (Dashboard for Premium Blog Authors tracking "Drops")

/app/(app)/dashboard/page.tsx (User Dashboard & History)

Implement the Advanced User Tiering State (Zustand):

Create a store/useUserStore.ts utilizing Zustand with persist middleware.

Define the state interface to handle our complex tiering and gamification:

tier: 'GUEST' | 'FREE' | 'PRO'

aiQueriesRemaining: number (0 for GUEST, 5 for FREE, Infinity for PRO).

toolHistory: Array<HistoryItem> (GUEST: disabled/0 limit, FREE: max 10 items, PRO: max 50 items).

learningProgress: Record<tutorialId, progressPercentage> (GUEST: disabled).

premiumDaysRemaining: number (Track 30-day extensions from daily AI quizzes & referrals).

creatorDrops: number (Virtual currency: 50 Blog Likes = 1 Drop).

creatorLevel: number (Levels up at 50, 100, 200 Drops, unlocking ad-revenue share).

Actions: login(), upgradeToPro(), addHistory(), awardDrop(), grantPremiumExtension().

Implement Complex Tier Guard Components (/components/auth/TierGuard.tsx):

This component must intelligently wrap Tools, Tutorials, and Creator Features.

Logic Requirements:

Tools: GUEST seeing a FREE tool = "Login Required" overlay. FREE seeing AI tool with 0 queries = "Upgrade to Pro" paywall.

Tutorials: GUEST = Renders tutorial but injects Ad-blocks and disables progress saving. FREE = Ad-supported, progress saved, but "Certification" buttons are locked. PRO = Ad-free, AI Learning Assistant unlocked, Certification exams unlocked.

Creator Hub: Only accessible to PRO users. GUEST/FREE see an upsell landing page explaining the "Drops" reward system.

Implement Accessibility & OS Hooks (/components/layout/AccessibilityWidget.tsx):

Build a "Dot Overlay" (a floating, draggable Action Button using Framer Motion) present across the app for quick access to the Command Palette (Cmd+K), recent tools, and Notifications.

Implement the Web Share Target API logic so mobile users can share text/images directly to mazhai.org from their OS.

Mock the Ecosystem Registry & Gamification:

Create config/ecosystem.ts.

Export a tools array (id, name, requiredTier, isAiTool).

Export a tutorials array (id, title, certificationAvailable).

Build a mock UI component for the "Daily Premium AI Quiz". If a PRO user completes it, they hit a mock endpoint that triggers grantPremiumExtension(30).

Output Requirements:
Execute the terminal commands to set up the app, then provide the exact code for:

The complex useUserStore.ts

The multi-purpose TierGuard.tsx

The floating AccessibilityWidget.tsx (Dot Overlay)

A sample [toolId]/page.tsx showing how history limits and sharing intents are handled.

Do not use generic placeholders; write production-grade, highly styled Tailwind code adhering to the dark "Code-to-Cloud" aesthetic.
🚀 Master Prompt: Scaffold Mazhai.org Next.js Ecosystem (SEO & Trending Tech Optimized)

Context:
You are an expert Full-Stack Architect and Technical SEO Specialist focusing on Next.js 14 (App Router), Tailwind CSS, and trending AI-driven SaaS platforms. I am building mazhai.org, a high-traffic, hyper-SEO-optimized developer ecosystem consisting of three core pillars:

The Tool Hub: 100+ developer utilities and AI tools.

The Learning Hub: Programming tutorials, AI-assisted learning tracks, and 3-year certifications.

The Creator Economy: A "Drops" based reward system for premium users who author technical blogs.

Please read the provided context and execute Phase 1 and Phase 2 of the project setup based on strict User Tiering, Accessibility, Gamification, and elite Technical SEO standards.

Directives:

Initialize the Project (Trending Stack):

Create a Next.js 14 App Router project with TypeScript using Server Components by default for maximum SEO performance.

Install tailwind-merge, clsx, lucide-react, framer-motion (for hardware-accelerated animations), zustand, and @vercel/og (for dynamic social cards).

Initialize shadcn/ui with a dark mode default theme. Set the primary accent color to a neon green (e.g., #deff9a). Utilize modern UI trends like glassmorphism, bento grids, and subtle radial gradients.

Folder Structure & SEO Architecture Setup:
Create the following directory structure inside /app, ensuring absolute SEO readiness:

/app/(marketing)/page.tsx (High-conversion landing page)

/app/(marketing)/blog/page.tsx (Public Blog Feed with pagination)

/app/(app)/tools/page.tsx (Tool grid)

/app/(app)/tools/[toolId]/page.tsx (Dynamic tool renderer)

/app/(app)/learn/page.tsx (Tutorials & Learning Tracks)

/app/(app)/creator-hub/page.tsx (Dashboard for Premium Blog Authors)

/app/sitemap.ts & /app/robots.txt (Dynamic SEO routing)

/app/api/og/route.tsx (Dynamic OpenGraph Image Generator for tools/blogs)

Implement the Advanced User Tiering State (Zustand):

Create a store/useUserStore.ts utilizing Zustand with persist middleware.

Define the state interface to handle complex tiering and gamification:

tier: 'GUEST' | 'FREE' | 'PRO'

aiQueriesRemaining: number (0 for GUEST, 5 for FREE, Infinity for PRO).

toolHistory: Array<HistoryItem> (GUEST: disabled/0 limit, FREE: max 10 items, PRO: max 50 items).

learningProgress: Record<tutorialId, progressPercentage> (GUEST: disabled).

premiumDaysRemaining: number (Track 30-day extensions from daily AI quizzes & referrals).

creatorDrops: number (Virtual currency: 50 Blog Likes = 1 Drop).

creatorLevel: number (Levels up at 50, 100, 200 Drops, unlocking ad-revenue share).

Actions: login(), upgradeToPro(), addHistory(), awardDrop(), grantPremiumExtension().

Implement SEO-Safe Tier Guard Components (/components/auth/TierGuard.tsx):

This component must intelligently wrap Tools, Tutorials, and Creator Features WITHOUT harming SEO. Public content must remain crawlable.

Logic Requirements:

Tools: GUEST seeing a FREE tool = "Login Required" overlay (Ensure SoftwareApplication JSON-LD schema is still rendered in the background for Googlebots).

Tutorials: GUEST = Renders tutorial but injects Ad-blocks and disables progress saving. FREE = Ad-supported, progress saved. PRO = Ad-free, AI Learning Assistant unlocked.

Creator Hub: Only accessible to PRO users. GUEST/FREE see an SEO-optimized upsell landing page explaining the "Drops" reward system.

Implement Accessibility, Core Web Vitals & OS Hooks (/components/layout/AccessibilityWidget.tsx):

Adhere strictly to WCAG 2.1 AAA accessibility. Use semantic HTML (nav, main, aside, article) and ARIA attributes perfectly.

Build a "Dot Overlay" (a floating, draggable Action Button using Framer Motion) present across the app for quick access to the Command Palette (Cmd+K).

Implement the Web Share Target API logic so mobile users can share text/images directly to mazhai.org from their OS.

Mock the Ecosystem Registry & Structured Data:

Create config/ecosystem.ts.

Export a tools array (id, name, requiredTier, isAiTool, metaDescription, canonicalUrl).

Build a utility function that generates Google-compliant JSON-LD structured data for every tool and blog post automatically.

Output Requirements:
Execute the terminal commands to set up the app, then provide the exact code for:

The global layout.tsx demonstrating the Next.js Metadata API (Title templates, OpenGraph, Twitter cards).

The complex useUserStore.ts

The multi-purpose TierGuard.tsx (Handling UX and SEO fallbacks)

The floating AccessibilityWidget.tsx (Dot Overlay)

A sample [toolId]/page.tsx showing how history limits, sharing intents, and generateMetadata are handled.

Do not use generic placeholders; write production-grade, highly styled Tailwind code adhering to the dark "Code-to-Cloud" aesthetic. Optimize everything for a 100/100/100/100 Lighthouse score.
🚀 Master Prompt: Scaffold Mazhai.org (Local-First Enterprise Architecture)

Context:
You are an expert Enterprise Full-Stack Architect specializing in Local-First Web Applications, Next.js 14 (App Router), WebAssembly (Wasm), WebGPU, and Zero-Trust Security. I am building mazhai.org, a privacy-first developer tool hub that utilizes the user's own hardware (Zero-Compute paradigm) to save backend server costs and guarantee data sovereignty.

Please read the provided architecture context and execute the project setup strictly adhering to these Local-First principles. Do not default to traditional REST API server-side processing for heavy tasks.

Core Directives:

1. Initialize the Monorepo (Trending Local-First Stack)

Create a Turborepo workspace.

apps/web: Next.js 14 App Router (Frontend). Configure next.config.ts for standalone output.

Install standard UI dependencies: tailwind-merge, clsx, lucide-react, framer-motion, shadcn/ui (Dark mode default, "Code-to-Cloud Fortress" aesthetic with #121212 background and #deff9a neon green accents).

Install Local-First core dependencies: lz-string (for zero-DB sharing), rxdb (for offline state and CRDT sync), @mlc-ai/web-llm (for local AI inference), and simple-peer (for WebRTC).

2. Folder Structure & Architecture Setup (in apps/web)

Scaffold the following precise directory structure:

/app/(marketing)/page.tsx (Landing page selling the "Absolute Privacy" and "Zero-Server" vision).

/app/(app)/tools/page.tsx (Tool grid registry).

/app/(app)/tools/[toolId]/page.tsx (Dynamic tool renderer using next/dynamic to lazy-load heavy Wasm modules).

/lib/local-db/ (RxDB schema definitions and CRDT sync logic).

/lib/wasm/ (Directory for Web Workers that will execute compiled Rust/Java Wasm binaries).

/lib/ai/ (WebLLM initialization and BYOK fallback logic).

/lib/p2p/ (WebRTC signaling and data channel logic).

3. Implement Cryptographic Local-First State (/lib/local-db/schema.ts)

Define RxDB collections for UserSettings, ToolHistory, and AI_Quota.

The Security Hook: Implement a middleware/hook (useLocalDatabase.ts) that validates the AI_Quota document. The quota (5 free queries/day) is signed by a backend JWS. If the signature fails validation on the client side (indicating local tampering), gracefully degrade the user to the GUEST tier.

4. Implement Zero-Database Sharing (/lib/utils/sharing.ts)

Implement generateShareLink(toolId, payload): Compress the JSON/Text payload using LZString.compressToEncodedURIComponent(code) and append it as a URL hash fragment (#data=...).

Implement parseShareLink(): A React hook that runs on mount, decompresses the hash fragment, and populates the tool's editor state instantly, bypassing the database entirely.

5. Implement Zero-Cost Edge AI (/lib/ai/webllm.ts)

Write a robust service to initialize the @mlc-ai/web-llm engine.

Logic: Detect navigator.gpu.

If available: Fetch and cache the Llama-3-8B-Instruct-q4f32_1-MLC (or similar 4-bit quantized SLM) into the browser's IndexedDB. Run inference locally.

If unavailable: Render a "Bring Your Own Key" (BYOK) component allowing the user to input an OpenAI/Anthropic API key, sending requests directly from the client to the external API provider.

6. Implement Web Worker Offloading (/components/tools/WasmRunner.tsx)

Create a generic React component or hook that spawns a Web Worker to execute Wasm files. Ensure the main UI thread (React) never blocks while the Wasm module generates RSA keys or parses massive AST trees. Include Subresource Integrity (SRI) checks before Wasm execution.

Output Requirements:
Do not use generic placeholders. Write robust, production-grade, highly-styled Tailwind code. Provide the exact, complete code for:

package.json showing the specific local-first libraries.

lib/local-db/schema.ts and the JWS validation hook.

lib/utils/sharing.ts (LZ-String implementation).

lib/ai/webllm.ts (WebGPU detection and BYOK fallback).

A sample tool page (app/(app)/tools/json-formatter/page.tsx) demonstrating how it reads an LZ-String payload from the URL, executes the formatting logic entirely client-side, and saves the history to RxDB.