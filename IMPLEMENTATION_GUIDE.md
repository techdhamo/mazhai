# 🌧️ Mazhai.org - Complete Implementation Guide

## Overview

Mazhai is a **privacy-first developer tools platform** built on a revolutionary **local-first architecture**. This guide explains the complete system implementation, theories, and deployment strategy.

---

## 🎯 Core Architecture Principles

### 1. **Local-First Computing**

**Theory**: Instead of processing data on servers, we execute computations directly on the user's device using WebAssembly and native browser APIs.

**Benefits**:
- **Privacy**: Data never leaves the user's device
- **Scalability**: Server load stays constant regardless of user count
- **Speed**: No network latency, near-native performance
- **Offline**: Core features work without internet

**Implementation**:
- Tools run as client-side JavaScript/TypeScript
- Heavy computations compiled to WebAssembly (Wasm)
- AI inference using WebGPU and local models

---

### 2. **Tiered Access Control**

**Theory**: Zustand state management with persistent localStorage tracks user tier and enforces access gates.

**Tiers**:
- **GUEST**: 3 basic tools (JSON Formatter, Base64, UUID Generator)
- **FREE**: 50+ tools + 5 AI queries/day
- **PRO** (₹199/mo): Unlimited AI + advanced crypto tools + creator features

**Implementation**:
```typescript
// State persists across sessions
const { tier, aiQueriesRemaining } = useUserStore();

// TierGuard component enforces access
<TierGuard requiredTier="FREE" isAiTool={true}>
  <ToolComponent />
</TierGuard>
```

---

### 3. **Zero-Database Snippet Sharing**

**Theory**: Compress data using LZ-String and encode directly into URL fragments.

**Implementation**:
```typescript
// Compress and share
const compressed = LZString.compressToEncodedURIComponent(jsonData);
const shareUrl = `mazhai.org/tool/json#${compressed}`;

// Decompress on load
const data = LZString.decompressFromEncodedURIComponent(window.location.hash.slice(1));
```

**Benefits**:
- No database storage required
- Instant sharing
- Privacy preserved (data in URL, not server)

---

## 📁 Project Structure

```
mazhai/
├── web/                          # Next.js 14 Frontend
│   ├── app/
│   │   ├── page.tsx             # Landing page
│   │   ├── tools/
│   │   │   ├── page.tsx         # Tools directory
│   │   │   └── [toolId]/page.tsx # Dynamic tool router
│   │   ├── layout.tsx           # Root layout
│   │   └── globals.css          # Dark theme styles
│   ├── components/
│   │   ├── layout/
│   │   │   ├── Navbar.tsx       # Navigation with auth state
│   │   │   └── Footer.tsx       # Footer links
│   │   ├── auth/
│   │   │   └── TierGuard.tsx    # Access control component
│   │   ├── ui/                  # Reusable UI components
│   │   └── tools/               # Individual tool implementations
│   │       ├── json-formatter.tsx
│   │       ├── base64-encoder.tsx
│   │       └── uuid-generator.tsx
│   ├── store/
│   │   └── useUserStore.ts      # Zustand state management
│   ├── config/
│   │   └── toolsConfig.ts       # Tool registry
│   ├── types/
│   │   └── index.ts             # TypeScript definitions
│   └── lib/
│       └── utils.ts             # Utility functions
├── server/                       # Spring Boot Backend (To be implemented)
├── hybrid/                       # React Native Mobile App (Future)
└── jmeter/                       # Load testing configs
```

---

## 🎨 Design System: "Code-to-Cloud Fortress"

**Color Palette**:
- Background: `#121212` (Deep black)
- Foreground: `#ededed` (Light gray)
- Primary: `#deff9a` (Neon green)
- Secondary: `#3b82f6` (Electric blue)
- Accent: `#2a2a2a` (Dark gray)

**Typography**:
- Sans: Geist Sans
- Mono: Geist Mono

**Visual Elements**:
- Cyber-grid background pattern
- Glassmorphism effects
- Neon accents on hover
- Dark mode default

---

## 🔧 Frontend Implementation Details

### State Management (Zustand)

**Why Zustand?**
- Lightweight (1KB)
- No boilerplate (unlike Redux)
- Built-in persistence
- TypeScript-first

**Key Features**:
```typescript
// Automatic localStorage sync
persist(
  (set, get) => ({
    tier: 'GUEST',
    aiQueriesRemaining: 0,
    // ... state
  }),
  { name: 'mazhai-user-storage' }
)

// AI quota management with 24-hour reset
consumeAiQuery: () => {
  if (Date.now() > state.aiQueriesResetAt) {
    resetQuota();
  }
  if (state.aiQueriesRemaining > 0) {
    set({ aiQueriesRemaining: state.aiQueriesRemaining - 1 });
    return true;
  }
  return false;
}
```

### Dynamic Tool Loading

**Theory**: Code-splitting to avoid bloating the initial bundle.

**Implementation**:
```typescript
// Lazy load tool components
const ToolComponent = dynamic(
  () => import(`@/components/tools/${toolId}`),
  { loading: () => <LoadingSpinner /> }
);
```

**Benefits**:
- Initial bundle stays small (~200KB)
- Tools load on-demand
- Better performance

### Tool Registry Pattern

**Centralized configuration**:
```typescript
export const toolsConfig: ToolConfig[] = [
  {
    id: 'json-formatter',
    name: 'JSON Formatter',
    tier: 'GUEST',
    isAiTool: false,
    category: 'Data',
    // ...
  },
  // ... 100+ tools
];
```

**Benefits**:
- Single source of truth
- Easy to add new tools
- Type-safe access control

---

## 🚀 Backend Architecture (Spring Boot)

### Responsibilities

The backend is a **lightweight control plane** that handles:

1. **Authentication**
   - Issue JWS (JSON Web Signature) tokens
   - OAuth integration (Google, GitHub)
   - Firebase Phone Auth validation

2. **Payment Processing**
   - Razorpay/Stripe webhook listeners
   - Subscription tier updates
   - Invoice generation

3. **CRDT Synchronization**
   - Receive state diffs from clients
   - Resolve conflicts
   - Broadcast to other devices

4. **Rate Limiting**
   - Redis-based quota tracking
   - IP-based guest limits
   - API key validation

### Technology Stack

- **Java 21** with Virtual Threads
- **Spring Boot 3.x** with GraalVM AOT
- **PostgreSQL** for user data
- **Redis** for rate limiting & caching
- **Kafka** for event streaming (optional)

### API Endpoints

```
POST /api/auth/login          # Email/Phone login
POST /api/auth/exchange       # Exchange Firebase token for JWS
GET  /api/auth/me             # Get current user
POST /api/payment/webhook     # Razorpay/Stripe webhooks
POST /api/sync/push           # CRDT state sync
GET  /api/sync/pull           # Fetch latest state
```

---

## 🔐 Security Implementation

### 1. **Stateless Authentication**

**JWS Tokens** (not JWT):
- Signed but not encrypted
- Stored in HttpOnly cookies
- Short-lived (24 hours)
- Refresh token rotation

### 2. **CORS Configuration**

```java
@Configuration
public class SecurityConfig {
  @Bean
  public CorsConfigurationSource corsConfigurationSource() {
    CorsConfiguration config = new CorsConfiguration();
    config.setAllowedOrigins(List.of("https://mazhai.org"));
    config.setAllowedMethods(List.of("GET", "POST"));
    config.setAllowCredentials(true);
    return source;
  }
}
```

### 3. **Rate Limiting**

**Redis-based sliding window**:
```java
@RateLimiter(key = "#request.remoteAddr", limit = 100, window = 3600)
public Response handleRequest(HttpServletRequest request) {
  // Process request
}
```

---

## 📊 Database Schema

### Users Table
```sql
CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email VARCHAR(255) UNIQUE,
  phone VARCHAR(20) UNIQUE,
  name VARCHAR(255),
  tier VARCHAR(20) DEFAULT 'FREE',
  created_at TIMESTAMP DEFAULT NOW(),
  updated_at TIMESTAMP DEFAULT NOW()
);
```

### Subscriptions Table
```sql
CREATE TABLE subscriptions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID REFERENCES users(id),
  tier VARCHAR(20),
  status VARCHAR(20),
  started_at TIMESTAMP,
  expires_at TIMESTAMP,
  razorpay_subscription_id VARCHAR(255)
);
```

### AI Quota Table
```sql
CREATE TABLE ai_quotas (
  user_id UUID PRIMARY KEY REFERENCES users(id),
  queries_remaining INT DEFAULT 5,
  reset_at TIMESTAMP,
  updated_at TIMESTAMP DEFAULT NOW()
);
```

---

## 🌐 Deployment Strategy

### Frontend (Vercel/Netlify)

**Build Configuration**:
```json
{
  "framework": "nextjs",
  "buildCommand": "npm run build",
  "outputDirectory": ".next",
  "installCommand": "npm install"
}
```

**Environment Variables**:
```
NEXT_PUBLIC_API_URL=https://api.mazhai.org
NEXT_PUBLIC_FIREBASE_API_KEY=...
```

### Backend (3-Node Cluster)

**Laptop 1**: Cloudflare Tunnel + Next.js Static Assets
**Laptop 2**: Spring Boot API (Port 8080)
**Laptop 3**: PostgreSQL + Redis

**Cloudflare Tunnel Setup**:
```bash
cloudflared tunnel create mazhai
cloudflared tunnel route dns mazhai api.mazhai.org
cloudflared tunnel run mazhai
```

### Domain Configuration

```
mazhai.org          → Vercel (Frontend)
api.mazhai.org      → Cloudflare Tunnel → Laptop 2
```

---

## 🧪 Testing Strategy

### Frontend Tests
- **Unit**: Jest + React Testing Library
- **E2E**: Playwright
- **Visual**: Chromatic

### Backend Tests
- **Unit**: JUnit 5
- **Integration**: Testcontainers
- **Load**: JMeter (in `/jmeter` folder)

### Load Testing Targets
- 1,000 concurrent users
- 10,000 requests/minute
- <200ms p95 latency

---

## 📈 Monitoring & Observability

### Metrics
- **Frontend**: Vercel Analytics
- **Backend**: Spring Boot Actuator + Prometheus
- **Database**: PostgreSQL pg_stat_statements

### Logging
- **Structured JSON logs**
- **Log levels**: ERROR, WARN, INFO, DEBUG
- **Correlation IDs** for request tracing

---

## 🎓 Learning Resources

### Key Concepts to Understand

1. **WebAssembly (Wasm)**
   - Binary instruction format for web
   - Near-native performance
   - Language-agnostic (Rust, C++, Java via GraalVM)

2. **WebGPU**
   - Modern GPU API for web
   - Enables local AI inference
   - Successor to WebGL

3. **CRDTs (Conflict-free Replicated Data Types)**
   - Data structures that automatically resolve conflicts
   - Enable offline-first sync
   - Examples: LWW-Register, G-Counter

4. **Virtual Threads (Java 21)**
   - Lightweight threads (millions possible)
   - Simplifies async programming
   - Perfect for I/O-bound operations

---

## 🚀 Next Steps

### Phase 1: MVP (Current)
- ✅ Next.js frontend with 3 working tools
- ✅ Zustand state management
- ✅ Tier-based access control
- ⏳ Spring Boot backend
- ⏳ PostgreSQL setup
- ⏳ Authentication flow

### Phase 2: Enhancement
- WebLLM integration for local AI
- RxDB for offline-first storage
- WebRTC for collaborative tools
- Mobile app (React Native)

### Phase 3: Scale
- CDN optimization
- Database replication
- Horizontal scaling
- Advanced analytics

---

## 📝 Development Commands

### Frontend
```bash
cd web
npm install
npm run dev          # Development server
npm run build        # Production build
npm run lint         # ESLint check
```

### Backend (To be created)
```bash
cd server
./mvnw spring-boot:run     # Development server
./mvnw clean package       # Production build
./mvnw test                # Run tests
```

---

## 🤝 Contributing

When adding new tools:

1. Add configuration to `config/toolsConfig.ts`
2. Create component in `components/tools/[tool-name].tsx`
3. Implement tool logic (client-side only)
4. Add to appropriate category
5. Test tier access control

---

## 📄 License

Proprietary - All rights reserved

---

**Built with ❤️ using local-first architecture**
