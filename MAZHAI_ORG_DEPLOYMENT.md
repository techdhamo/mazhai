# Mazhai.org Production Deployment Guide

**Domain:** mazhai.org  
**Infrastructure:** GraalVM + Cloudflare Tunnel  
**Status:** Ready for deployment

---

## 🌐 Domain Configuration

### Cloudflare Dashboard Setup

Your domain **mazhai.org** is configured in Cloudflare. Here's the complete setup:

#### 1. DNS Records

```
Type    Name        Content                         Proxy   TTL
CNAME   mazhai.org  <tunnel-id>.cfargotunnel.com   Proxied Auto
CNAME   api         <tunnel-id>.cfargotunnel.com   Proxied Auto
CNAME   metrics     <tunnel-id>.cfargotunnel.com   Proxied Auto
CNAME   grafana     <tunnel-id>.cfargotunnel.com   Proxied Auto
CNAME   www         mazhai.org                      Proxied Auto
```

#### 2. SSL/TLS Settings

- **SSL/TLS encryption mode:** Full (strict)
- **Always Use HTTPS:** On
- **Automatic HTTPS Rewrites:** On
- **Minimum TLS Version:** 1.2
- **TLS 1.3:** On

#### 3. Security Settings

- **Security Level:** Medium
- **Challenge Passage:** 30 minutes
- **Browser Integrity Check:** On
- **Privacy Pass Support:** On

---

## 🚇 Cloudflare Tunnel Setup

### Create Tunnel

```bash
# Install cloudflared (if not already installed)
brew install cloudflare/cloudflare/cloudflared

# Login to Cloudflare
cloudflared tunnel login

# Create tunnel
cloudflared tunnel create mazhai-production

# Note the Tunnel ID and credentials file location
```

### Configure Tunnel

The tunnel configuration is in `cloudflare-tunnel-config.yml`:

```yaml
tunnel: mazhai-production
credentials-file: /etc/cloudflared/credentials.json

ingress:
  - hostname: mazhai.org
    service: http://localhost:3000  # Next.js frontend
  
  - hostname: api.mazhai.org
    service: http://localhost:10200  # Spring Boot backend
  
  - hostname: metrics.mazhai.org
    service: http://localhost:9090  # Prometheus
  
  - hostname: grafana.mazhai.org
    service: http://localhost:3001  # Grafana
  
  - service: http_status:404
```

### Route DNS

```bash
# Route mazhai.org to tunnel
cloudflared tunnel route dns mazhai-production mazhai.org

# Route subdomains
cloudflared tunnel route dns mazhai-production api.mazhai.org
cloudflared tunnel route dns mazhai-production metrics.mazhai.org
cloudflared tunnel route dns mazhai-production grafana.mazhai.org
```

### Start Tunnel

```bash
# Run tunnel with config
cloudflared tunnel --config cloudflare-tunnel-config.yml run mazhai-production

# Or run as service (recommended for production)
sudo cloudflared service install
sudo systemctl start cloudflared
sudo systemctl enable cloudflared
```

---

## 🚀 Application Deployment

### Current Status

✅ **Frontend (Next.js)** - Running on port 3000  
❌ **Backend (Spring Boot)** - Lombok compilation issue  
✅ **Cloudflare Tunnel** - Configuration ready  
✅ **Domain** - mazhai.org configured

### Backend Fix Required

The backend has a Lombok annotation processor issue with Java 25/GraalVM. Two solutions:

**Option 1: Use Java 21 (Recommended)**

```bash
# Switch to Java 21
sdk use java 21.0.2-graalce

# Or with SDKMAN
sdk install java 21.0.2-graalce
sdk default java 21.0.2-graalce

# Rebuild
cd backend
mvn clean spring-boot:run
```

**Option 2: Manual Lombok Configuration**

```bash
# Add Lombok to annotation processor path
export MAVEN_OPTS="-Djava.version=21"

# Build with explicit Lombok processing
mvn clean compile -Dmaven.compiler.annotationProcessorPaths=org.projectlombok:lombok:1.18.30
```

---

## 📊 Service Architecture

```
Internet
    ↓
Cloudflare Edge Network (DDoS protection, CDN, SSL)
    ↓
Cloudflare Tunnel (encrypted connection)
    ↓
Your Server (localhost)
    ├─ mazhai.org → localhost:3000 (Next.js)
    ├─ api.mazhai.org → localhost:10200 (Spring Boot)
    ├─ metrics.mazhai.org → localhost:9090 (Prometheus)
    └─ grafana.mazhai.org → localhost:3001 (Grafana)
```

---

## 🔧 Production Deployment Steps

### 1. Prepare Environment

```bash
cd /Users/dhamo/lab/mazhai

# Create production environment file
cp .env.production .env

# Update with production values
vim .env
```

### 2. Start Services

```bash
# Start PostgreSQL
brew services start postgresql@14

# Initialize database
./scripts/setup-database.sh

# Start backend (once Lombok issue is fixed)
cd backend
mvn spring-boot:run

# Start frontend
cd ../web
npm run build
npm start  # Production mode
```

### 3. Start Cloudflare Tunnel

```bash
# Test tunnel
cloudflared tunnel --config cloudflare-tunnel-config.yml run mazhai-production

# Install as service (production)
sudo cloudflared service install
sudo systemctl start cloudflared
sudo systemctl status cloudflared
```

### 4. Verify Deployment

```bash
# Check frontend
curl https://mazhai.org

# Check API
curl https://api.mazhai.org/api/actuator/health

# Check metrics
curl https://metrics.mazhai.org

# Check Grafana
curl https://grafana.mazhai.org
```

---

## 🔐 Security Configuration

### Cloudflare Firewall Rules

```javascript
// Block bad bots
(cf.client.bot) and not (cf.verified_bot_category in {"Search Engine Crawler"})

// Rate limiting
(http.request.uri.path contains "/api/auth/login") and 
(rate(5m) > 10)

// Geographic restrictions (if needed)
(ip.geoip.country in {"CN" "RU"}) and 
(http.request.uri.path contains "/api/")
```

### WAF Rules

Enable:
- ✅ OWASP Core Ruleset
- ✅ Cloudflare Managed Ruleset
- ✅ Cloudflare Specials

### Page Rules

```
URL: mazhai.org/*
Settings:
  - Always Use HTTPS: On
  - Auto Minify: JS, CSS, HTML
  - Brotli: On
  - Cache Level: Standard
```

---

## 📈 Monitoring

### Cloudflare Analytics

- **Traffic:** Real-time visitor analytics
- **Security:** Threat analytics and blocked requests
- **Performance:** Page load times, bandwidth
- **Tunnel Health:** Connection status, latency

### Application Monitoring

```bash
# Prometheus metrics
https://metrics.mazhai.org

# Grafana dashboards
https://grafana.mazhai.org
  Username: admin
  Password: (from .env)

# Application logs
docker-compose -f docker-compose.production.yml logs -f
```

---

## 🔄 CI/CD Pipeline (Future)

```yaml
# .github/workflows/deploy.yml
name: Deploy to mazhai.org

on:
  push:
    branches: [main]

jobs:
  deploy:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      
      - name: Build Backend
        run: |
          cd backend
          mvn clean package -DskipTests
      
      - name: Build Frontend
        run: |
          cd web
          npm ci
          npm run build
      
      - name: Deploy via SSH
        run: |
          ssh user@server 'cd /path/to/mazhai && ./scripts/deploy-production.sh'
```

---

## 🐛 Troubleshooting

### Tunnel Not Connecting

```bash
# Check tunnel status
cloudflared tunnel info mazhai-production

# Check logs
sudo journalctl -u cloudflared -f

# Restart tunnel
sudo systemctl restart cloudflared
```

### DNS Not Resolving

```bash
# Check DNS propagation
dig mazhai.org
dig api.mazhai.org

# Flush DNS cache (macOS)
sudo dscacheutil -flushcache
sudo killall -HUP mDNSResponder
```

### SSL Certificate Issues

- Ensure SSL/TLS mode is "Full (strict)" in Cloudflare
- Check origin certificate is valid
- Verify tunnel is using HTTPS to origin

---

## 📞 Support

**Cloudflare Dashboard:** https://dash.cloudflare.com/  
**Tunnel Documentation:** https://developers.cloudflare.com/cloudflare-one/connections/connect-apps/  
**Mazhai Documentation:** `/COMPLETE_INTEGRATION_SUMMARY.md`

---

## ✅ Deployment Checklist

- [ ] Java 21/GraalVM installed and configured
- [ ] Backend compiling successfully
- [ ] Frontend built for production
- [ ] PostgreSQL database initialized
- [ ] Environment variables configured
- [ ] Cloudflare tunnel created
- [ ] DNS records configured
- [ ] SSL certificates verified
- [ ] Firewall rules enabled
- [ ] Monitoring dashboards configured
- [ ] Backup strategy implemented
- [ ] Health checks passing

---

## 🎯 Next Steps

1. **Fix Lombok Issue:** Switch to Java 21 or configure annotation processing
2. **Build Backend:** `mvn clean package`
3. **Start Services:** Run all services on correct ports
4. **Configure Tunnel:** Set up Cloudflare tunnel with credentials
5. **Test Locally:** Verify all endpoints work
6. **Deploy:** Start tunnel and verify public access
7. **Monitor:** Check Cloudflare analytics and application metrics

---

**Mazhai.org is ready to go live! 🚀**

Once the backend Lombok issue is resolved, you'll have a fully functional production deployment with:
- ✅ Custom domain (mazhai.org)
- ✅ SSL/TLS encryption
- ✅ DDoS protection
- ✅ Global CDN
- ✅ Zero-trust security
- ✅ Complete monitoring stack
