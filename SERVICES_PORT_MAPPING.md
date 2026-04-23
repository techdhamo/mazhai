# Mazhai Services - Port Mapping

Complete port allocation for all Mazhai microservices starting from port 10200.

## Port Allocation Strategy

**Base Port:** 10200  
**Range:** 10200 - 10299 (100 ports reserved)  
**Series:** 10200, 10201, 10202, 10203, ... (sequential allocation)

---

## 🎯 Core Services

### MEAF & Authentication Service
- **Port:** `10200`
- **Service:** Combined MEAF + Auth + Search
- **Endpoints:**
  - `/api/meaf/*` - MEAF entitlement APIs
  - `/api/auth/*` - Authentication APIs
  - `/api/search/*` - Search engine APIs
- **Status:** ✅ Active
- **URL:** http://localhost:10200

### Frontend (Next.js)
- **Port:** `3000` (development)
- **Service:** Next.js web application
- **Status:** ✅ Active
- **URL:** http://localhost:3000

---

## 📊 Database & Cache

### PostgreSQL
- **Port:** `5432`
- **Service:** Primary database
- **Database:** `mazhai`
- **Status:** ✅ Active

### Redis
- **Port:** `6379`
- **Service:** Cache & session store
- **Status:** ✅ Active

---

## 🔧 Microservices (Future Expansion)

### Identity & Provider Multiplexing
- **Port:** `10201`
- **Service:** OAuth provider aggregation
- **Status:** 🔄 Planned

### Master Sync Hub
- **Port:** `10202`
- **Service:** CRDT sync coordination
- **Status:** 🔄 Planned

### Audit & Compliance (Aran Vault)
- **Port:** `10203`
- **Service:** Immutable audit logging
- **Status:** 🔄 Planned

### Billing & Gamification
- **Port:** `10204`
- **Service:** Usage tracking & rewards
- **Status:** 🔄 Planned

### WebRTC Signaling
- **Port:** `10205`
- **Service:** P2P connection signaling
- **Status:** 🔄 Planned

### Edge AI Inference
- **Port:** `10206`
- **Service:** Local AI model serving
- **Status:** 🔄 Planned

---

## 📡 Infrastructure Services

### Nginx Reverse Proxy
- **Port:** `80` (HTTP), `443` (HTTPS), `7000` (API Gateway)
- **Service:** Load balancer & ingress
- **Status:** 🔄 Planned

### Prometheus
- **Port:** `9090`
- **Service:** Metrics collection
- **Status:** ✅ Active (Docker)

### Grafana
- **Port:** `3001`
- **Service:** Metrics visualization
- **Status:** ✅ Active (Docker)

### Loki
- **Port:** `3100`
- **Service:** Log aggregation
- **Status:** ✅ Active (Docker)

---

## 🔍 Search & Indexing

### Elasticsearch (Optional)
- **Port:** `10210`
- **Service:** Advanced search engine
- **Status:** 🔄 Optional (using PostgreSQL full-text for now)

### Typesense (Optional)
- **Port:** `10211`
- **Service:** Typo-tolerant search
- **Status:** 🔄 Optional

---

## 🧪 Development & Testing

### API Documentation (Swagger)
- **Port:** `10220`
- **Service:** OpenAPI documentation
- **Status:** 🔄 Planned

### Mock Services
- **Port:** `10221`
- **Service:** Testing mock server
- **Status:** 🔄 Planned

---

## 🌐 External Integrations

### Cloudflare Tunnel
- **Port:** N/A (outbound only)
- **Service:** Public internet access
- **Status:** ✅ Active (Docker)

---

## 📝 Service Discovery

All services register with the following pattern:

```
Service Name: mazhai-{service-name}
Host: localhost (development) | service-name (Docker)
Port: 10200 + offset
Health Check: /api/actuator/health
```

---

## 🔐 Security Ports

### SSL/TLS Termination
- **Port:** `443`
- **Service:** HTTPS traffic
- **Certificate:** Self-signed (dev) | Let's Encrypt (prod)

---

## 📊 Current Active Services

| Service | Port | Status | URL |
|---------|------|--------|-----|
| MEAF + Auth + Search | 10200 | ✅ Active | http://localhost:10200/api |
| Next.js Frontend | 3000 | ✅ Active | http://localhost:3000 |
| PostgreSQL | 5432 | ✅ Active | postgresql://localhost:5432/mazhai |
| Redis | 6379 | ✅ Active | redis://localhost:6379 |
| Prometheus | 9090 | ✅ Active | http://localhost:9090 |
| Grafana | 3001 | ✅ Active | http://localhost:3001 |
| Loki | 3100 | ✅ Active | http://localhost:3100 |

---

## 🚀 Quick Start Commands

```bash
# Start MEAF + Auth + Search Service
cd backend
mvn spring-boot:run
# Access: http://localhost:10200/api/actuator/health

# Start Frontend
cd web
npm run dev
# Access: http://localhost:3000

# Start All Services (Docker)
docker-compose -f docker-compose.production.yml up -d

# Check Service Health
curl http://localhost:10200/api/actuator/health
curl http://localhost:10200/api/auth/health
curl http://localhost:10200/api/search/autocomplete?query=hash&limit=5
```

---

## 🔄 Port Conflict Resolution

If ports are already in use:

```bash
# Check what's using a port
lsof -i :10200

# Kill process on port
kill -9 $(lsof -t -i:10200)

# Change port in application.yml
server:
  port: 10200  # Change to available port
```

---

## 📈 Scaling Strategy

**Horizontal Scaling:**
- MEAF Service: Ports 10200, 10250, 10251 (3 instances)
- Load balanced via Nginx on port 7000

**Vertical Scaling:**
- Increase JVM heap: `-Xmx2g`
- Increase connection pool: `hikari.maximum-pool-size: 20`

---

## 🎯 Production Deployment

**3-Node Cluster:**
- **Node 1:** Ports 10200-10209 (Primary + MEAF + Auth)
- **Node 2:** Ports 10210-10219 (Replicas + Sync + Audit)
- **Node 3:** Ports 10220-10229 (Replicas + WebRTC + AI)

**Load Balancer:**
- Nginx on port 7000 distributes to all nodes

---

## 📞 Support

For port allocation requests or conflicts:
- Check this document first
- Reserve ports in blocks of 10
- Update this file when adding new services
- Use environment variables for port configuration
