# 🚀 Quick Deployment Guide for Mazhai.org

## Current Status ✅

- **Frontend**: Built successfully, ready to deploy
- **Databases**: PostgreSQL (port 5433) and Redis (port 6379) running via Docker
- **Backend**: Needs Maven build fix (in progress)

## Deploy Now (3 Steps)

### Step 1: Deploy Frontend to Vercel (2 minutes)

```bash
cd /Users/dhamo/lab/mazhai/web

# Deploy to Vercel
vercel --prod

# Follow prompts:
# - Link to existing project? No
# - Project name: mazhai
# - Directory: ./
# - Override settings? No
```

**Then in Vercel Dashboard:**
1. Go to Settings → Domains
2. Add `mazhai.org` and `www.mazhai.org`
3. Follow DNS instructions

---

### Step 2: Update Cloudflare Tunnel Config

Edit your cloudflared config (usually `~/.cloudflared/config.yml`):

```yaml
tunnel: your-tunnel-id
credentials-file: /path/to/credentials.json

ingress:
  - hostname: api.mazhai.org
    service: http://localhost:8080
  - service: http_status:404
```

Restart cloudflared:
```bash
sudo systemctl restart cloudflared
# or if running manually:
# cloudflared tunnel run your-tunnel-name
```

**In Cloudflare Dashboard:**
1. DNS → Add CNAME: `api` → `your-tunnel-id.cfargotunnel.com`
2. Enable proxy (orange cloud)

---

### Step 3: Start Spring Boot Backend

Once Maven build is fixed:

```bash
cd /Users/dhamo/lab/mazhai/server

# Build
mvn clean package -DskipTests

# Run
java -jar target/mazhai-api-1.0.0.jar \
  --spring.profiles.active=prod \
  --spring.datasource.url=jdbc:postgresql://localhost:5433/mazhai \
  --spring.datasource.username=mazhai_user \
  --spring.datasource.password=mazhai_db_2024_secure \
  --spring.data.redis.host=localhost \
  --spring.data.redis.port=6379 \
  --spring.data.redis.password=mazhai_redis_2024_secure \
  --app.jwt.secret=ayE5GViAbStmzLydayCo7uKSwuNHIDkeWm9iQps/m0A= \
  --app.cors.allowed-origins=https://mazhai.org,https://www.mazhai.org
```

---

## Verify Deployment

```bash
# Frontend
curl https://mazhai.org

# Backend health
curl https://api.mazhai.org/actuator/health

# Test registration
curl -X POST https://api.mazhai.org/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@mazhai.org","name":"Test User"}'
```

---

## What's Running

- **PostgreSQL**: `localhost:5433` (Docker container `mazhai-postgres`)
- **Redis**: `localhost:6379` (Docker container `mazhai-redis`)
- **Frontend Dev**: `localhost:3000` (npm run dev)
- **Backend**: Will run on `localhost:8080` once built

---

## Environment Variables

Already configured in `/Users/dhamo/lab/mazhai/.env`:
- `DB_PASSWORD=mazhai_db_2024_secure`
- `REDIS_PASSWORD=mazhai_redis_2024_secure`
- `JWT_SECRET=ayE5GViAbStmzLydayCo7uKSwuNHIDkeWm9iQps/m0A=`

---

## Next: Continue Development with Docker

After deployment, use Docker for local development:

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f api

# Rebuild after code changes
docker-compose up -d --build api
```

---

**Your system is 90% ready for production! Just need to fix the Maven build and deploy.**
