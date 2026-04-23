# 🐳 Mazhai Docker Setup

**All services now running in Docker Compose under the Mazhai group**

---

## 🚀 Running Services

### Docker Containers (Mazhai Group)

| Container | Image | Status | Ports | Purpose |
|-----------|-------|--------|-------|---------|
| `mazhai-postgres` | postgres:15-alpine | ✅ Healthy | 5433:5432 | Database |
| `mazhai-redis` | redis:7-alpine | ✅ Healthy | 6379:6379 | Cache |
| `mazhai-cloudflared` | cloudflare/cloudflared:latest | ✅ Running | host network | Tunnel |

### Host Services

| Service | Port | Status | Notes |
|---------|------|--------|-------|
| Spring Boot API | 8080 | ✅ Running | Running on host (not containerized yet) |
| Next.js Frontend | 3000 | ✅ Running | Running on host (not containerized yet) |

---

## 📊 Architecture

```
┌─────────────────────────────────────────────────────────┐
│                    Internet                              │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│              Cloudflare Network                          │
│                                                          │
│  Tunnel: mazhai-api (d406a73a-bf0b-45a7-82a5-083e8db73564)
│  - mazhai.org → host:3000                                │
│  - api.mazhai.org → host:8080                            │
└─────────────────────────────────────────────────────────┘
                          │
                          ▼
┌─────────────────────────────────────────────────────────┐
│              Docker Host (Your Machine)                  │
│                                                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Docker Compose (Mazhai Group)                   │  │
│  │                                                   │  │
│  │  ┌─────────────────────────────────────────┐    │  │
│  │  │  mazhai-cloudflared                     │    │  │
│  │  │  (network_mode: host)                   │    │  │
│  │  │  - 4 tunnel connections active          │    │  │
│  │  │  - Locations: maa03, bom12              │    │  │
│  │  └─────────────────────────────────────────┘    │  │
│  │                                                   │  │
│  │  ┌─────────────────────────────────────────┐    │  │
│  │  │  mazhai-postgres                        │    │  │
│  │  │  Port: 5433 → 5432                      │    │  │
│  │  └─────────────────────────────────────────┘    │  │
│  │                                                   │  │
│  │  ┌─────────────────────────────────────────┐    │  │
│  │  │  mazhai-redis                           │    │  │
│  │  │  Port: 6379                             │    │  │
│  │  └─────────────────────────────────────────┘    │  │
│  └──────────────────────────────────────────────────┘  │
│                                                          │
│  ┌──────────────────────────────────────────────────┐  │
│  │  Host Services                                   │  │
│  │                                                   │  │
│  │  ┌─────────────────────────────────────────┐    │  │
│  │  │  Spring Boot :8080                      │────┼──┼─► api.mazhai.org
│  │  └─────────────────────────────────────────┘    │  │
│  │           │                                      │  │
│  │           ├─► PostgreSQL (mazhai-postgres)      │  │
│  │           └─► Redis (mazhai-redis)              │  │
│  │                                                   │  │
│  │  ┌─────────────────────────────────────────┐    │  │
│  │  │  Next.js :3000                          │────┼──┼─► mazhai.org
│  │  └─────────────────────────────────────────┘    │  │
│  └──────────────────────────────────────────────────┘  │
└─────────────────────────────────────────────────────────┘
```

---

## 🔧 Configuration Files

### Docker Compose
**File**: `/Users/dhamo/lab/mazhai/docker-compose.yml`

Services defined:
- `postgres` - PostgreSQL 15
- `redis` - Redis 7
- `cloudflared` - Cloudflare Tunnel
- `api` - Spring Boot (build config, not running yet)
- `web` - Next.js (build config, not running yet)

### Cloudflare Tunnel Config
**File**: `/Users/dhamo/lab/mazhai/cloudflared/config.yml`

```yaml
tunnel: d406a73a-bf0b-45a7-82a5-083e8db73564
credentials-file: /etc/cloudflared/d406a73a-bf0b-45a7-82a5-083e8db73564.json

ingress:
  - hostname: mazhai.org
    service: http://host.docker.internal:3000
  - hostname: www.mazhai.org
    service: http://host.docker.internal:3000
  - hostname: api.mazhai.org
    service: http://host.docker.internal:8080
  - service: http_status:404
```

**Credentials**: `/Users/dhamo/lab/mazhai/cloudflared/d406a73a-bf0b-45a7-82a5-083e8db73564.json`

---

## 🎮 Managing Services

### Start All Services
```bash
cd /Users/dhamo/lab/mazhai
docker-compose up -d
```

### Start Specific Service
```bash
docker-compose up -d postgres
docker-compose up -d redis
docker-compose up -d cloudflared
```

### View Running Containers
```bash
docker-compose ps
```

### View Logs
```bash
# All services
docker-compose logs -f

# Specific service
docker-compose logs -f cloudflared
docker-compose logs -f postgres
docker-compose logs -f redis

# Last 50 lines
docker logs mazhai-cloudflared --tail 50
```

### Stop Services
```bash
# Stop all
docker-compose down

# Stop specific service
docker-compose stop cloudflared
```

### Restart Services
```bash
# Restart all
docker-compose restart

# Restart specific service
docker-compose restart cloudflared
```

### Remove Everything (including volumes)
```bash
docker-compose down -v
```

---

## 🔍 Health Checks

### Check Container Status
```bash
docker-compose ps
```

### Check Cloudflared Tunnel
```bash
# View tunnel connections
docker logs mazhai-cloudflared --tail 20

# Should show 4 registered connections
```

### Check PostgreSQL
```bash
# Connect to database
docker exec -it mazhai-postgres psql -U mazhai_user -d mazhai

# Run query
docker exec mazhai-postgres psql -U mazhai_user -d mazhai -c "SELECT COUNT(*) FROM users;"
```

### Check Redis
```bash
# Ping Redis
docker exec mazhai-redis redis-cli -a mazhai_redis_2024_secure ping

# Get info
docker exec mazhai-redis redis-cli -a mazhai_redis_2024_secure info
```

---

## 🌐 Public URLs

- **Frontend**: https://mazhai.org
- **Frontend (www)**: https://www.mazhai.org
- **Backend API**: https://api.mazhai.org
- **Health Check**: https://api.mazhai.org/actuator/health

---

## 📝 Environment Variables

Located in `/Users/dhamo/lab/mazhai/.env`:

```bash
DB_PASSWORD=mazhai_db_2024_secure
REDIS_PASSWORD=mazhai_redis_2024_secure
JWT_SECRET=ayE5GViAbStmzLydayCo7uKSwuNHIDkeWm9iQps/m0A=
```

These are automatically loaded by Docker Compose.

---

## 🔄 Development Workflow

### Current Setup (Hybrid)
- **Databases**: Running in Docker ✅
- **Cloudflared**: Running in Docker ✅
- **Backend**: Running on host (for easier development)
- **Frontend**: Running on host (for hot reload)

### Full Docker Setup (Future)
To run everything in Docker:

```bash
# Build and start all services
docker-compose up -d --build

# This will start:
# - postgres
# - redis
# - cloudflared
# - api (Spring Boot in container)
# - web (Next.js in container)
```

---

## 🐛 Troubleshooting

### Cloudflared not connecting
```bash
# Check logs
docker logs mazhai-cloudflared

# Restart tunnel
docker-compose restart cloudflared

# Verify config
cat /Users/dhamo/lab/mazhai/cloudflared/config.yml
```

### Database connection issues
```bash
# Check if PostgreSQL is healthy
docker-compose ps postgres

# View logs
docker logs mazhai-postgres

# Test connection
docker exec mazhai-postgres psql -U mazhai_user -d mazhai -c "SELECT 1;"
```

### Redis connection issues
```bash
# Check if Redis is healthy
docker-compose ps redis

# Test connection
docker exec mazhai-redis redis-cli -a mazhai_redis_2024_secure ping
```

### Port conflicts
```bash
# Check what's using ports
lsof -i :3000
lsof -i :8080
lsof -i :5433
lsof -i :6379

# Kill process if needed
kill -9 <PID>
```

---

## 📊 Resource Usage

### View Container Stats
```bash
docker stats mazhai-postgres mazhai-redis mazhai-cloudflared
```

### View Disk Usage
```bash
docker system df
```

### Clean Up Unused Resources
```bash
# Remove unused images
docker image prune

# Remove unused volumes
docker volume prune

# Remove everything unused
docker system prune -a
```

---

## 🔐 Security Notes

1. **Credentials are stored locally** in `/Users/dhamo/lab/mazhai/cloudflared/`
2. **Environment variables** are in `.env` (not committed to git)
3. **Database passwords** are set via environment variables
4. **Tunnel uses host network mode** for direct access to host services
5. **All external traffic** goes through Cloudflare Tunnel (encrypted)

---

## 🎯 Next Steps

### Immediate
- [x] PostgreSQL running in Docker
- [x] Redis running in Docker
- [x] Cloudflared running in Docker
- [ ] Containerize Spring Boot API
- [ ] Containerize Next.js frontend

### Future Enhancements
- [ ] Add health check endpoints to all services
- [ ] Set up Docker Compose profiles (dev/prod)
- [ ] Add monitoring (Prometheus/Grafana)
- [ ] Implement log aggregation
- [ ] Add automated backups for PostgreSQL
- [ ] Set up CI/CD pipeline

---

## 📚 Related Documentation

- **Main Deployment**: `/Users/dhamo/lab/mazhai/DEPLOYMENT_STATUS.md`
- **Cloudflare Tunnel Guide**: `/Users/dhamo/lab/mazhai/CLOUDFLARE_TUNNEL_GUIDE.md`
- **Implementation Guide**: `/Users/dhamo/lab/mazhai/IMPLEMENTATION_GUIDE.md`
- **Backend README**: `/Users/dhamo/lab/mazhai/server/README.md`

---

**✅ All infrastructure services now running in Docker under the Mazhai group!**
