📋 Execution Plan: Mazhai.org Frontend Development & Architecture

This document provides a comprehensive, step-by-step technical blueprint for building the mazhai.org Next.js frontend. It is designed to be executed by an AI coding assistant (like Windsurf or Cursor) or a frontend engineering team, ensuring strict adherence to the SaaS tiering logic and optimal rendering performance.

Phase 1: Foundation & Scaffolding (The Aesthetic Core)

Objective: Establish a lightning-fast, visually striking foundation using the "Code-to-Cloud Fortress" aesthetic.

1.1 Next.js App Router Initialization:

Execute npx create-next-app@latest . --typescript --tailwind --app --eslint.

Update next.config.ts to include output: 'standalone' to prepare for lightweight Docker multi-stage builds.

1.2 UI Library & Theme Configuration:

Initialize shadcn/ui with the "slate" base.

Integrate next-themes to force a strict Dark Mode default. Set the primary accent color in tailwind.config.ts to Neon Green (#deff9a) and Electric Blue for secondary accents.

Install specific shadcn/ui components: button, card, dialog (for modals), dropdown-menu, toast, and input.

1.3 Global Layout & Navigation:

Build a responsive, glassmorphism Navbar (sticky top) containing the logo, standard navigation links, and dynamic Auth buttons (Login / Dashboard).

Build the Footer containing SEO links and legal/compliance pages.

1.4 Command Palette (Global Search):

Integrate cmdk (Command K). This is crucial for navigating 100+ tools. Users should be able to press Cmd+K, type "JSON", and instantly jump to the JSON Formatter tool.

1.5 Landing Page (/app/page.tsx):

Build a high-conversion static landing page. Features a hero section with framer-motion text reveals, a grid showcasing the most popular tools, and clear "Pricing/Tiers" sections highlighting the ₹199 Pro plan.

Phase 2: State Management & Tier Enforcement (The Gatekeeper)

Objective: Implement bulletproof, edge-compatible logic to track user quotas and enforce the SaaS paywalls (Guest vs. Free vs. Pro).

2.1 Zustand Store Setup (store/useUserStore.ts):

Create a global store to manage:

isLoggedIn (boolean)

user (object containing name, email, and ID)

tier (enum: 'GUEST' | 'FREE' | 'PRO')

aiQueriesRemaining (number: defaults to 0 for Guest, 5 for Free, Infinity for Pro).

Utilize Zustand's persist middleware to sync this state with localStorage for instantaneous UI updates upon refresh.

2.2 Next.js Edge Middleware (middleware.ts):

Intercept requests to /dashboard and /tools/*.

Read the HttpOnly JWS cookie. If the token is missing and the route requires authentication, seamlessly redirect the user to /login?callbackUrl=[current-path].

2.3 The <TierGuard> Component:

Create a High-Order Component to wrap individual tools.

Logic: Accepts requiredTier and isAiTool as props.

If a GUEST views a FREE tool, it renders a blurred version of the tool behind a "Login Required" lock screen.

If a FREE user executes an AI tool, it triggers an action to decrement aiQueriesRemaining. If the count hits 0, it pops up the "Upgrade to Pro" payment modal.

Phase 3: The Tool Engine & Dynamic Routing (Performance Optimization)

Objective: Build the architecture to host 100+ developer utilities without bloating the initial JavaScript bundle size.

3.1 The Dynamic Tool Registry (config/toolsConfig.ts):

Create a strongly-typed TypeScript array containing metadata for every tool.

Example properties: id: 'json-formatter', name: 'JSON Formatter', category: 'Data', tier: 'FREE', isAi: false, icon: 'Braces'.

3.2 The Tool Directory (/app/tools/page.tsx):

A beautifully designed grid interface that iterates over toolsConfig.ts. Include a sidebar with category filters (Cryptography, String Manipulation, AI Tools) for easy browsing.

3.3 Dynamic Tool Renderer (/app/tools/[toolId]/page.tsx):

CRITICAL: Do not import all 100 tools directly. Use next/dynamic (React Lazy Loading) to fetch the specific tool component chunk only when the user navigates to its URL.

3.4 Execution Strategies:

Client-Side Tools (e.g., Base64, Case Converter): Execute entirely in the browser using plain JavaScript/TypeScript for zero latency.

Server-Side/Heavy Tools (e.g., AI Explainer, JWT Validation): The React component gathers the input, makes a fetch POST request to the Spring Boot API Gateway, handles loading states (spinners/skeletons), and renders the response.

3.5 The "Share Snippet" Feature:

Add a "Share" button to tool outputs. When clicked, post the payload to the backend, receive a unique short-link (e.g., mazhai.org/s/xyz), and copy it to the user's clipboard.

Phase 4: The Content Engine (SEO & MDX Blog)

Objective: Drive massive organic developer traffic through highly optimized technical content.

4.1 Content Architecture (next-mdx-remote):

Configure the app to read markdown (.mdx) files from a local /content/blog directory. This allows you to write blog posts in pure Markdown with embedded React components.

4.2 Syntax Highlighting:

Integrate rehype-pretty-code (powered by Shiki) to provide beautiful, VS-Code style syntax highlighting for code blocks within your blog posts.

4.3 Blog Views:

Build /app/blog/page.tsx: The index page listing all articles with tags, read times, and pagination.

Build /app/blog/[slug]/page.tsx: The individual article view.

4.4 SEO & OpenGraph Dynamics:

Ensure every blog post and tool page exports strict metadata (Title, Description, Canonical URL).

Use @vercel/og to dynamically generate OpenGraph preview images based on the tool name or blog post title so links shared on Twitter/LinkedIn look highly professional.

Phase 5: Auth & Monetization Integration (The Revenue Engine)

Objective: Connect the frontend to the multi-provider authentication backend and the payment gateways to convert traffic to revenue.

5.1 The Authentication Flow (Firebase + Spring Boot):

Build the /login page with standard UI (Phone Number Input, Email Input, Google/GitHub OAuth buttons).

Integrate the Firebase JS SDK. When a user inputs their phone number, Firebase sends the SMS and handles the OTP verification on the client side.

Once Firebase verifies the OTP, take the Firebase Identity Token and send it to your Spring Boot /api/auth/exchange endpoint to receive your secure, internal JWS session cookie.

5.2 The Personal Dashboard (/app/dashboard/page.tsx):

Build a user hub displaying current Subscription Status, remaining AI Queries, and a table of recently used tools and generated snippets.

5.3 Checkout & Webhooks (Stripe / Razorpay):

Integrate the Razorpay/Stripe checkout modal triggered by the "Upgrade to Pro" buttons.

Flow: User pays -> Payment Gateway sends a webhook to the Spring Boot backend -> Backend updates PostgreSQL -> Next.js frontend calls /api/auth/me to refresh the user data and instantly unlocks the Pro features in the Zustand store.
📋 Execution Plan: Mazhai.org Local-First Development

This blueprint guides the development of the mazhai.org Next.js frontend and Spring Boot Control Plane. It strictly adheres to the "Zero-Compute" paradigm, ensuring the 3-node server cluster remains protected while delivering an uncompromising, privacy-first developer experience.

Phase 1: Foundation & Edge Delivery

1.1 Next.js 14 Initialization: Scaffold the App Router project using React 18+. Configure next.config.ts for standalone output and highly aggressive static caching at the Cloudflare Edge.

1.2 UI & Theming: Implement Tailwind CSS and shadcn/ui using the dark "Code-to-Cloud Fortress" aesthetic.

1.3 Transient State: Implement Zustand strictly for volatile UI state (e.g., active theme, command palette open/close state, active sidebar tabs).

1.4 Static Marketing: Build the landing page (/app/page.tsx) explicitly marketing the "Absolute Privacy" and "Zero-Server Execution" value propositions to enterprise developers.

Phase 2: Offline-First Data & Cryptographic Quotas

2.1 Local Database Integration: Integrate RxDB (or WatermelonDB) to serve as the encrypted, offline-first NoSQL database running entirely within the user's browser.

2.2 Schema Definitions: Create robust collections for ToolHistory, UserSettings, and AI_Quota.

2.3 Cryptographic Quota Enforcement: * Implement the logic for the Free Tier (5 queries/day).

The Spring Boot backend will cryptographically sign the AI_Quota document using JWS upon login.

Build a frontend interceptor that verifies this signature before allowing WebLLM execution. If the user manipulates their local IndexedDB to get more queries, the signature validation fails, and the app gracefully degrades to the Guest tier.

2.4 CRDT Synchronization: Implement a background Web Worker that silently resolves state changes using Conflict-free Replicated Data Types (CRDTs), pushing minimal diffs to the Spring Boot backend only when network connectivity is available.

Phase 3: WebAssembly (Wasm) Execution & Security

3.1 Dynamic Wasm Routing: Build the dynamic route /app/tools/[toolId]/page.tsx. Use next/dynamic to ensure heavy Wasm binaries are only downloaded when explicitly requested.

3.2 Web Worker Offloading: Wrap all .wasm executions (e.g., AST parsing, RSA Keypair generation) inside dedicated Web Workers. This guarantees the main React UI thread never freezes during heavy cryptographic or formatting computations.

3.3 Wasm Integrity & Obfuscation: * Implement Subresource Integrity (SRI) hash checking on the frontend before executing any Wasm chunk to ensure malicious browser extensions haven't tampered with the tools.

Ensure the CI/CD pipeline obfuscates proprietary Wasm modules during compilation.

3.4 Tier Gating: Enforce access controls. Guests are restricted to 3 basic Wasm tools. Free/Pro users unlock the 50+ tool library based on their validated local JWS state.

Phase 4: Zero-Cost Edge AI & Graceful Degradation

4.1 WebLLM Integration: Integrate @mlc-ai/web-llm into the frontend.

4.2 Model Caching Strategy: Build an elegant "AI Initialization" loading screen. Upon first use, download a 4-bit quantized SLM (e.g., Llama-3-8B-Instruct-q4f32_1-MLC) directly into the browser's IndexedDB cache for permanent offline availability.

4.3 Hardware Detection & BYOK Fallback: * Implement a check for navigator.gpu.

If supported: Route inference through the local Apple Silicon or dedicated GPU.

If unsupported (Graceful Degradation): Automatically trigger the "Bring Your Own Key" (BYOK) modal. Allow the user to input their Anthropic/OpenAI API key. Route subsequent AI requests directly from the client to the external API, bypassing our servers entirely.

Phase 5: Zero-Database Snippet Sharing & WebRTC

5.1 LZ-String Compression: Integrate the lz-string library. When a user clicks "Share Snippet," compress the code payload and encode it directly into the URL fragment (e.g., mazhai.org/tool/json#encoded_payload).

5.2 Snippet Hydration: Update tool entry pages to check window.location.hash on load, decompress the payload, and instantly populate the editor without ever querying a backend database.

5.3 WebRTC Multiplayer Collaboration: * Implement WebRTC Data Channels for real-time multiplayer features (e.g., collaborative Regex building).

Build the signaling logic where browsers exchange SDP offers/answers to establish a direct P2P connection, achieving <20ms latency.

Phase 6: The Spring Boot "Control Plane"

6.1 Signaling & Handshakes: Develop ultra-lightweight Java 21 endpoints to act as the WebRTC signaling server (exchanging IP addresses in <10ms).

6.2 Authentication Hub: Build the authentication endpoints that validate OAuth/OTP credentials and issue the stateless JWS tokens required for local tier enforcement.

6.3 Payment & Sync Hub: Implement the Razorpay/Stripe webhook listeners to update subscription tiers, and construct the master synchronization hub for processing incoming CRDT data diffs from mobile and web clients.