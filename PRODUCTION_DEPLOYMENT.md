# 🚀 Mazhai.org Production Deployment Guide

## Quick Start (Using Existing Cloudflare Tunnel)

Since you already have Cloudflare Tunnel running, we'll deploy in this order:

### Step 1: Deploy Frontend to Vercel (5 minutes)

```bash
cd web

# Install Vercel CLI if not already installed
npm install -g vercel

# Login to Vercel
vercel login

# Deploy to production
vercel --prod
```

**Configure Custom Domain in Vercel Dashboard:**
1. Go to your project settings
2. Add domain: `mazhai.org`
3. Add domain: `www.mazhai.org`
4. Follow DNS instructions (point to Vercel)

**Expected Result:** Frontend live at `https://mazhai.org`

---

### Step 2: Set Up Databases (10 minutes)

```bash
# Create .env file from example
cp .env.example .env

# Edit .env and set secure passwords
nano .env

# Start PostgreSQL and Redis with Docker
docker-compose up -d postgres redis

# Verify databases are running
docker-compose ps

# Check PostgreSQL
docker exec -it mazhai-postgres psql -U mazhai_user -d mazhai -c "SELECT version();"

# Check Redis
docker exec -it mazhai-redis redis-cli -a your_redis_password ping
```

**Expected Result:** PostgreSQL on `localhost:5432`, Redis on `localhost:6379`

---

### Step 3: Build and Deploy Spring Boot Backend (10 minutes)

```bash
cd server

# Build the JAR
./mvnw clean package -DskipTests

# Run with production profile
java -jar target/mazhai-api-1.0.0.jar --spring.profiles.active=prod \
  --spring.datasource.password=your_db_password \
  --app.jwt.secret=your_jwt_secret \
  --spring.data.redis.password=your_redis_password

# Or use Docker
cd ..
docker-compose up -d api
```

**Expected Result:** API running on `localhost:8080`

---

### Step 4: Configure Cloudflare Tunnel for api.mazhai.org

Since cloudflared is already running, update your tunnel configuration:

```bash
# Edit your cloudflared config (usually at ~/.cloudflared/config.yml)
nano ~/.cloudflared/config.yml
```

Add/update the ingress rules:

```yaml
tunnel: your-tunnel-id
credentials-file: /path/to/credentials.json

ingress:
  - hostname: api.mazhai.org
    service: http://localhost:8080
  - service: http_status:404
```

```bash
# Restart cloudflared service
sudo systemctl restart cloudflared

# Or if running manually
cloudflared tunnel run your-tunnel-name
```

**Configure DNS in Cloudflare Dashboard:**
1. Go to DNS settings for mazhai.org
2. Add CNAME record: `api` → `your-tunnel-id.cfargotunnel.com`
3. Enable proxy (orange cloud)

**Expected Result:** API accessible at `https://api.mazhai.org`

---

### Step 5: Test Production Deployment

```bash
# Test frontend
curl https://mazhai.org

# Test backend health
curl https://api.mazhai.org/actuator/health

# Test API endpoint
curl -X POST https://api.mazhai.org/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","name":"Test User"}'
```

**Expected Response:**
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "...",
    "email": "test@example.com",
    "name": "Test User",
    "tier": "FREE",
    "aiQueriesRemaining": 5
  }
}
```

---

## Docker Development Setup (After Deployment)

For continued development with Docker:

```bash
# Start all services
docker-compose up -d

# View logs
docker-compose logs -f

# Stop all services
docker-compose down

# Rebuild after code changes
docker-compose up -d --build api
```

**Services:**
- Frontend: `http://localhost:3000`
- Backend: `http://localhost:8080`
- PostgreSQL: `localhost:5432`
- Redis: `localhost:6379`

---

## Environment Variables Checklist

Create `.env` file in project root:

```bash
# Required for production
DB_PASSWORD=<generate-secure-password>
REDIS_PASSWORD=<generate-secure-password>
JWT_SECRET=<generate-with-openssl-rand-base64-32>

# Optional (add later)
GOOGLE_CLIENT_ID=
GOOGLE_CLIENT_SECRET=
GITHUB_CLIENT_ID=
GITHUB_CLIENT_SECRET=
RAZORPAY_KEY_ID=
RAZORPAY_KEY_SECRET=
```

**Generate secure secrets:**
```bash
# Generate JWT secret
openssl rand -base64 32

# Generate passwords
openssl rand -base64 24
```

---

## Monitoring & Maintenance

### Health Checks

```bash
# Frontend
curl https://mazhai.org

# Backend
curl https://api.mazhai.org/actuator/health

# Database
docker exec mazhai-postgres pg_isready -U mazhai_user

# Redis
docker exec mazhai-redis redis-cli -a your_password ping
```

### View Logs

```bash
# Backend logs
docker-compose logs -f api

# Database logs
docker-compose logs -f postgres

# All logs
docker-compose logs -f
```

### Database Backup

```bash
# Backup
docker exec mazhai-postgres pg_dump -U mazhai_user mazhai > backup_$(date +%Y%m%d).sql

# Restore
docker exec -i mazhai-postgres psql -U mazhai_user mazhai < backup_20240327.sql
```

---

## Troubleshooting

### Frontend not loading
- Check Vercel deployment status
- Verify DNS records point to Vercel
- Check browser console for errors

### Backend connection issues
- Verify cloudflared is running: `systemctl status cloudflared`
- Check Spring Boot logs: `docker-compose logs api`
- Test local connection: `curl http://localhost:8080/api/actuator/health`

### Database connection failures
- Check container status: `docker-compose ps`
- Verify credentials in `.env`
- Check logs: `docker-compose logs postgres`

---

## Security Checklist

- [x] Change all default passwords
- [x] Use HTTPS everywhere (Cloudflare + Vercel)
- [x] Enable Cloudflare proxy (orange cloud)
- [x] Set secure JWT_SECRET
- [ ] Configure rate limiting (Redis)
- [ ] Set up monitoring alerts
- [ ] Enable database backups
- [ ] Review CORS origins

---

## Next Steps After Deployment

1. **Test all features** - Verify tools work end-to-end
2. **Add more tools** - Implement JWT decoder and 97 more utilities
3. **Set up monitoring** - Prometheus + Grafana
4. **Configure backups** - Automated daily backups
5. **Add authentication** - Firebase Phone Auth
6. **Integrate payments** - Razorpay/Stripe
7. **Optimize performance** - CDN, caching, compression

---

## Quick Commands Reference

```bash
# Deploy frontend
cd web && vercel --prod

# Start databases
docker-compose up -d postgres redis

# Build backend
cd server && ./mvnw clean package

# Run backend
java -jar target/mazhai-api-1.0.0.jar --spring.profiles.active=prod

# Full Docker stack
docker-compose up -d

# View all logs
docker-compose logs -f

# Stop everything
docker-compose down
```

---

**Your Mazhai.org system is now live! 🎉**

Frontend: https://mazhai.org
Backend: https://api.mazhai.org
