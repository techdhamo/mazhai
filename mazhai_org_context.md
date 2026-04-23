🧠 Context Document: Mazhai.org SaaS & Tool Hub

1. Project Overview & Strategic Vision

mazhai.org is the consumer-facing SaaS and Developer Tool Hub of the Aran Ecosystem. Operating under a "Brand Duality" strategy, it acts as the Product-Led Growth (PLG) engine, completely separated from the high-ticket B2B consulting portfolio at dhamo.in.

It is designed to be a high-traffic, hyper-optimized web application that attracts developers globally via SEO. By offering 100+ flawless, lightning-fast utilities and local AI (Ollama) integrations, it builds daily active user (DAU) loops and converts free traffic into ₹199/month paid "Pro" subscribers.

2. Comprehensive Tech Stack & Infrastructure

Frontend Engine: Next.js 14+ (App Router) combined with React 18+. Selected for its Server-Side Rendering (SSR) superiority and edge caching capabilities.

UI/UX Aesthetics: Tailwind CSS paired with shadcn/ui components and framer-motion. The aesthetic is "The Code-to-Cloud Fortress": dark mode default (#121212), cyber-grid overlays, and high-contrast neon green/electric blue accents.

State Management: Zustand, utilizing specialized slices (e.g., createAuthSlice, createToolSlice) to persistently track user tiers, API quotas, and theme preferences across sessions.

Authentication (Provider Multiplexing): * SMS OTP: Firebase Phone Authentication (Client-side, leveraging the 10,000 free monthly quota).

Email Magic Links: Resend API (Backend-driven, leveraging the 3,000 free monthly quota).

Session Management: Stateless JSON Web Signatures (JWS) issued by the Spring Boot backend and stored exclusively in secure HttpOnly cookies.

Backend Bridge: API calls route securely through Cloudflare Tunnels to an on-premise/cloud-hosted Spring Boot 3 & GraalVM API Gateway, backed by PostgreSQL (User Data) and Redis (Rate Limiting/Auth Fallbacks).

3. Core Business Logic: The Tiering & Paywall Engine

The application must enforce strict "Login Friction" and "Compute Friction" to drive user acquisition and monetization without frustrating the user.

3.1 Guest (Unauthenticated)

Access Level: Read-only access to the Technical Blog (/blog). Access to exactly 3 highly-searched, low-compute client-side tools (e.g., Base64 Encoder, Word Counter, UUID Generator).

Limitations: IP-based rate limiting enforced via Next.js Middleware.

AI Access: 0 Queries. Any click on an AI tool (e.g., "AI Code Explainer") triggers an immediate, non-dismissible "Login to Unlock Free AI" modal.

UX Nuance: Guests cannot save tool execution history or generate permanent shareable snippet links.

3.2 Free Registered User (Authenticated)

Access Level: Unlocks the standard 50+ developer tools library (JWT Decoders, Formatters, Converters).

AI Quota Engine: Grants exactly 5 Free AI (Ollama) queries per rolling 24-hour period.

The Hook & Paywall: The UI must display a persistent visual tracker (e.g., a progress bar showing "3/5 Free AI Queries Remaining"). Upon attempting the 6th query, the system triggers the SaaS Paywall Modal, highlighting the value of the unlimited Pro tier.

UX Nuance: Unlocks the Personal Dashboard (/dashboard) showing tool execution history and allows the generation of 24-hour expiring "Shareable Snippet" links.

3.3 Pro Subscriber (SaaS - ₹199/mo or $5.99/mo)

Access Level: Unrestricted access to all 100+ tools, including heavy-compute operations (AST parsing, RSA key generation, large JSON formatting).

AI Access: Unlimited. Backend requests are placed in a high-priority Virtual Thread execution queue.

UX Nuance: 100% ad-free, allows the creation of permanent shareable snippet links, and grants access to CLI API keys for terminal-based tool execution.

4. Key Architectural Patterns & Implementations

4.1 Dynamic Tool Registry Pattern

To prevent the main JavaScript bundle from bloating when 100+ tools are added, the application must use a highly modular registry system.

Tools are defined in a central toolsConfig.ts array detailing metadata, required tier, and categories.

The /app/tools/[tool-id]/page.tsx dynamic route utilizes next/dynamic (React.lazy) to fetch and render the specific tool component only when requested by the user.

4.2 The Viral Loop (Shareable Snippets & Dynamic OG Images)

To drive organic growth, developers must be able to share their tool outputs.

Snippets: When a user formats a JSON payload, they can click "Share." The backend generates a unique ID (e.g., mazhai.org/s/x7aB9).

Dynamic SEO: The app/s/[id]/opengraph-image.tsx route uses @vercel/og to dynamically generate a Twitter/LinkedIn preview image showing a syntax-highlighted snapshot of the exact code they shared, massively increasing click-through rates.

4.3 Next.js Middleware Edge Guards

Security and routing logic must occur at the edge before rendering the page.

The middleware.ts file intercepts every request to /tools/*.

It verifies the presence of the HttpOnly JWS token. If missing and the requested tool is categorized as Tier.FREE or Tier.PRO in the tool registry, it seamlessly redirects the user to the login flow with a ?callbackUrl= parameter.

4.4 Clean Client-to-Server Fallback (AI Execution)

For tools requiring the Spring Boot / Ollama backend:

The frontend makes a standard fetch call. If the backend returns a 429 Too Many Requests (Redis quota exceeded) or 402 Payment Required (Free AI quota exhausted), the frontend catches the specific HTTP code and triggers the appropriate Zustand action to display the Paywall Modal, ensuring the user experience never breaks due to a raw API error.
🧠 Context Document: Mazhai.org Local-First SaaS Hub

1. Project Overview & Strategic Vision

mazhai.org is a privacy-first, ultra-fast Developer Tool Hub. It operates on a revolutionary "Zero-Compute" Local-First Architecture. Instead of relying on a massive, expensive backend cluster to process data, it utilizes the user's own device (CPU, GPU, and Neural Engines) to execute complex developer tools and AI models directly within the browser or mobile application.

The Strategic Advantage:

Absolute Privacy: Enterprise developers and security researchers can format proprietary JSON payloads, decode secure JWTs, and analyze internal code snippets with zero risk. The data mathematically never leaves their machine, bypassing strict corporate firewall policies.

Infinite Scalability: By offloading 99% of the computational weight to the client's hardware, our infrastructure costs are completely decoupled from our user growth. Whether we have 100 users or 100,000 users, the load on our 3-node server cluster remains near zero.

Offline Resilience: Developers can use the core utility suite on an airplane or in a subway tunnel.

2. The Detailed Local-First Tech Stack

Frontend Engine: Next.js 14+ (App Router) & React 18+. The framework acts primarily as a delivery mechanism, serving static bundles and Wasm modules heavily cached at the Cloudflare Edge.

Heavy Compute (WebAssembly - Wasm): Tools that traditionally require heavy backend processing (e.g., AST parsing, RSA Keypair generation, complex Regex execution, large file formatting) are written in Rust, C++, or Java and compiled into .wasm binaries. These execute inside Web Workers in the browser, running at near-native C++ speeds without freezing the main UI thread.

AI Inference (Zero-Cost Edge AI): We utilize @mlc-ai/web-llm to leverage the emerging WebGPU API. When a user requests an AI code explanation, the browser downloads a highly compressed, 4-bit quantized Small Language Model (e.g., Llama-3-8B-Instruct-q4f32_1-MLC) directly into the local IndexedDB cache. Inference runs entirely on the user's local Apple Silicon or dedicated GPU.

Local Data & State (RxDB / WatermelonDB): The application is strictly offline-first. User settings, tool execution history, and UI states are saved to a local, encrypted NoSQL database running in the browser.

State Synchronization (CRDTs): Data syncs silently in the background using Conflict-free Replicated Data Types (CRDTs). If a user formats JSON on their laptop, then opens the app on their phone, the CRDT protocol mathematically merges the local states seamlessly via the backend.

Zero-Database Snippet Sharing: When a user shares a code snippet, it is compressed using the lz-string library. The entire payload is encoded directly into the URL fragment (e.g., mazhai.org/tool/json#encoded_payload). The receiving browser decodes it instantly. This requires zero database storage and zero backend routing.

Backend (The Control Plane): Spring Boot 3 + GraalVM AOT. The 3-node laptop cluster is relegated purely to a lightweight "Control Plane." It only handles JWS (JSON Web Signature) authentication handshakes, Razorpay/Stripe webhook processing, and acting as the master synchronization hub for the CRDT data diffs.

3. Core Business Logic: Enforcing Local-First Tiering

A major challenge of Local-First architectures is preventing users from simply hacking the local client state to unlock premium features. Access to specific Wasm modules and AI limits is cryptographically gated:

Guest (Unauthenticated):

Access to 3 basic Wasm tools (e.g., Base64, Case Converters).

AI Access: 0 queries. UI triggers a "Login to Unlock" modal.

State is entirely volatile; clearing the browser cache wipes their history.

Free Registered User:

Unlocks the 50+ Wasm tool library.

AI Access: 5 Free WebLLM executions per day.

Enforcement: The local database tracks the execution count, but it is cryptographically signed by the Spring Boot backend upon login. If the user attempts to manipulate the local IndexedDB quota, the signature breaks, and the app gracefully degrades to the Guest tier.

Pro Subscriber (SaaS - ₹199/mo):

Unlocks unlimited local AI inference, heavy-compute Wasm modules (like advanced cryptographic suite), and enables cross-device sync for thousands of history items.

Pro status is validated at the edge by Next.js middleware verifying the HttpOnly JWS cookie before serving the premium Wasm chunks.

4. Key Architectural Patterns & Security

WebRTC Multiplayer Collaboration: For collaborative tools (e.g., two developers working on the same Regex pattern in real-time), users connect peer-to-peer via WebRTC Data Channels. The Spring Boot backend acts merely as a signaling server for 10 milliseconds to exchange IP addresses, after which all data flows directly between the two browsers with <20ms latency.

Graceful AI Degradation (BYOK): Not all users have hardware capable of WebGPU inference (e.g., older Android phones or corporate laptops with disabled hardware acceleration). The application detects navigator.gpu availability. If absent, the UI seamlessly transitions to a "Bring Your Own Key" (BYOK) mode, prompting the user to input their OpenAI or Anthropic API key. The API calls are then made directly from the client to OpenAI, bypassing our servers and preserving our zero-cost architecture.

Wasm Module Security & Integrity: To protect proprietary tool logic compiled into WebAssembly, the Wasm binaries are obfuscated during compilation. Additionally, the Next.js frontend verifies the Subresource Integrity (SRI) hashes of the Wasm chunks before execution to ensure they haven't been tampered with by malicious browser extensions.