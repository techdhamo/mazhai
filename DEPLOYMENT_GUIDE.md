# 🚀 Mazhai.org - Complete Deployment Guide

## Overview

This guide covers the complete deployment of the Mazhai ecosystem to production, including frontend, backend, database, and domain configuration.

---

## 📋 Pre-Deployment Checklist

### Domain & DNS
- [ ] Purchase domain: `mazhai.org`
- [ ] Configure DNS nameservers to Cloudflare
- [ ] Enable Cloudflare proxy (orange cloud)

### Infrastructure
- [ ] 3 laptops/servers ready
- [ ] PostgreSQL 15+ installed
- [ ] Redis 7+ installed
- [ ] Java 21+ installed
- [ ] Node.js 20+ installed

### Accounts & API Keys
- [ ] Vercel/Netlify account
- [ ] Cloudflare account
- [ ] Firebase project created
- [ ] Razorpay/Stripe account
- [ ] Google OAuth credentials
- [ ] GitHub OAuth credentials

---

## 🌐 Frontend Deployment (Vercel)

### Step 1: Prepare the Build

```bash
cd web

# Install dependencies
npm install

# Test production build locally
npm run build

# Test the build
npm run start
```

### Step 2: Deploy to Vercel

#### Option A: Vercel CLI

```bash
# Install Vercel CLI
npm install -g vercel

# Login
vercel login

# Deploy
vercel --prod
```

#### Option B: GitHub Integration

1. Push code to GitHub
2. Import repository in Vercel dashboard
3. Configure build settings:
   - **Framework**: Next.js
   - **Build Command**: `npm run build`
   - **Output Directory**: `.next`
   - **Install Command**: `npm install`

### Step 3: Environment Variables

Add in Vercel dashboard:

```
NEXT_PUBLIC_API_URL=https://api.mazhai.org
NEXT_PUBLIC_FIREBASE_API_KEY=your_firebase_api_key
NEXT_PUBLIC_FIREBASE_AUTH_DOMAIN=your_project.firebaseapp.com
NEXT_PUBLIC_FIREBASE_PROJECT_ID=your_project_id
```

### Step 4: Custom Domain

1. Go to Vercel project settings
2. Add domain: `mazhai.org` and `www.mazhai.org`
3. Follow DNS configuration instructions
4. Wait for SSL certificate provisioning

---

## 🖥️ Backend Deployment (3-Node Cluster)

### Node 1: Cloudflare Tunnel + Static Assets

#### Install Cloudflare Tunnel

```bash
# Download cloudflared
brew install cloudflared

# Or on Linux
wget https://github.com/cloudflare/cloudflared/releases/latest/download/cloudflared-linux-amd64.deb
sudo dpkg -i cloudflared-linux-amd64.deb
```

#### Authenticate

```bash
cloudflared tunnel login
```

#### Create Tunnel

```bash
# Create tunnel
cloudflared tunnel create mazhai-api

# Note the tunnel ID from output
# Example: Created tunnel mazhai-api with id 12345678-1234-1234-1234-123456789012
```

#### Configure Tunnel

Create `~/.cloudflared/config.yml`:

```yaml
tunnel: mazhai-api
credentials-file: /Users/youruser/.cloudflared/12345678-1234-1234-1234-123456789012.json

ingress:
  - hostname: api.mazhai.org
    service: http://localhost:8080
  - service: http_status:404
```

#### Route DNS

```bash
cloudflared tunnel route dns mazhai-api api.mazhai.org
```

#### Run as Service

```bash
# Install as service
sudo cloudflared service install

# Start service
sudo cloudflared service start

# Check status
sudo cloudflared service status
```

### Node 2: Spring Boot API

#### Build Application

```bash
cd server

# Build with Maven
./mvnw clean package -DskipTests

# The JAR will be in target/mazhai-api-1.0.0.jar
```

#### Create Production Configuration

Create `application-prod.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://node3-ip:5432/mazhai
    username: ${DB_USERNAME}
    password: ${DB_PASSWORD}
  
  data:
    redis:
      host: node3-ip
      port: 6379
      password: ${REDIS_PASSWORD}

server:
  port: 8080

app:
  jwt:
    secret: ${JWT_SECRET}
  cors:
    allowed-origins: https://mazhai.org,https://www.mazhai.org
```

#### Create Systemd Service

Create `/etc/systemd/system/mazhai-api.service`:

```ini
[Unit]
Description=Mazhai API Service
After=network.target

[Service]
Type=simple
User=mazhai
WorkingDirectory=/opt/mazhai
ExecStart=/usr/bin/java -jar /opt/mazhai/mazhai-api-1.0.0.jar --spring.profiles.active=prod
Restart=always
RestartSec=10

Environment="DB_USERNAME=mazhai_user"
Environment="DB_PASSWORD=your_secure_password"
Environment="REDIS_PASSWORD=your_redis_password"
Environment="JWT_SECRET=your_256_bit_secret_key"
Environment="GOOGLE_CLIENT_ID=your_google_client_id"
Environment="GOOGLE_CLIENT_SECRET=your_google_client_secret"

[Install]
WantedBy=multi-user.target
```

#### Deploy and Start

```bash
# Create user
sudo useradd -r -s /bin/false mazhai

# Create directory
sudo mkdir -p /opt/mazhai
sudo cp target/mazhai-api-1.0.0.jar /opt/mazhai/
sudo chown -R mazhai:mazhai /opt/mazhai

# Enable and start service
sudo systemctl daemon-reload
sudo systemctl enable mazhai-api
sudo systemctl start mazhai-api

# Check status
sudo systemctl status mazhai-api

# View logs
sudo journalctl -u mazhai-api -f
```

### Node 3: PostgreSQL + Redis

#### PostgreSQL Setup

```bash
# Install PostgreSQL
sudo apt install postgresql-15

# Create database and user
sudo -u postgres psql

CREATE DATABASE mazhai;
CREATE USER mazhai_user WITH ENCRYPTED PASSWORD 'your_secure_password';
GRANT ALL PRIVILEGES ON DATABASE mazhai TO mazhai_user;
\q
```

#### Configure PostgreSQL for Remote Access

Edit `/etc/postgresql/15/main/postgresql.conf`:

```
listen_addresses = 'node3-ip'
```

Edit `/etc/postgresql/15/main/pg_hba.conf`:

```
host    mazhai    mazhai_user    node2-ip/32    md5
```

Restart PostgreSQL:

```bash
sudo systemctl restart postgresql
```

#### Redis Setup

```bash
# Install Redis
sudo apt install redis-server

# Configure Redis
sudo nano /etc/redis/redis.conf
```

Update:

```
bind node3-ip
requirepass your_redis_password
```

Restart Redis:

```bash
sudo systemctl restart redis-server
```

---

## 🔒 Security Hardening

### SSL/TLS

Cloudflare automatically provides SSL certificates. Ensure:
- SSL/TLS encryption mode: **Full (strict)**
- Always Use HTTPS: **On**
- Automatic HTTPS Rewrites: **On**

### Firewall Rules

```bash
# Node 2 (API Server)
sudo ufw allow from node1-ip to any port 8080
sudo ufw allow from node3-ip to any port 8080
sudo ufw enable

# Node 3 (Database)
sudo ufw allow from node2-ip to any port 5432
sudo ufw allow from node2-ip to any port 6379
sudo ufw enable
```

### Environment Variables

Never commit secrets to Git. Use:
- Environment variables
- Secret management services (AWS Secrets Manager, HashiCorp Vault)
- Encrypted configuration files

---

## 📊 Monitoring Setup

### Application Monitoring

#### Prometheus + Grafana

```bash
# Install Prometheus
docker run -d -p 9090:9090 \
  -v /path/to/prometheus.yml:/etc/prometheus/prometheus.yml \
  prom/prometheus

# Install Grafana
docker run -d -p 3000:3000 grafana/grafana
```

Prometheus config (`prometheus.yml`):

```yaml
scrape_configs:
  - job_name: 'mazhai-api'
    static_configs:
      - targets: ['node2-ip:8080']
    metrics_path: '/api/actuator/prometheus'
```

### Log Aggregation

```bash
# Install Loki
docker run -d -p 3100:3100 grafana/loki

# Install Promtail
docker run -d \
  -v /var/log:/var/log \
  -v /path/to/promtail-config.yml:/etc/promtail/config.yml \
  grafana/promtail
```

### Uptime Monitoring

Use services like:
- UptimeRobot
- Pingdom
- StatusCake

Monitor:
- `https://mazhai.org`
- `https://api.mazhai.org/actuator/health`

---

## 🔄 CI/CD Pipeline

### GitHub Actions

Create `.github/workflows/deploy.yml`:

```yaml
name: Deploy Mazhai

on:
  push:
    branches: [main]

jobs:
  deploy-frontend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-node@v3
        with:
          node-version: '20'
      - run: cd web && npm install && npm run build
      - uses: amondnet/vercel-action@v25
        with:
          vercel-token: ${{ secrets.VERCEL_TOKEN }}
          vercel-org-id: ${{ secrets.VERCEL_ORG_ID }}
          vercel-project-id: ${{ secrets.VERCEL_PROJECT_ID }}
          vercel-args: '--prod'

  deploy-backend:
    runs-on: ubuntu-latest
    steps:
      - uses: actions/checkout@v3
      - uses: actions/setup-java@v3
        with:
          java-version: '21'
          distribution: 'temurin'
      - run: cd server && ./mvnw clean package -DskipTests
      - name: Deploy to Server
        uses: appleboy/scp-action@master
        with:
          host: ${{ secrets.SERVER_HOST }}
          username: ${{ secrets.SERVER_USER }}
          key: ${{ secrets.SSH_PRIVATE_KEY }}
          source: "server/target/mazhai-api-1.0.0.jar"
          target: "/opt/mazhai/"
      - name: Restart Service
        uses: appleboy/ssh-action@master
        with:
          host: ${{ secrets.SERVER_HOST }}
          username: ${{ secrets.SERVER_USER }}
          key: ${{ secrets.SSH_PRIVATE_KEY }}
          script: sudo systemctl restart mazhai-api
```

---

## 🧪 Post-Deployment Testing

### Health Checks

```bash
# Frontend
curl https://mazhai.org

# Backend
curl https://api.mazhai.org/actuator/health

# Expected: {"status":"UP"}
```

### API Testing

```bash
# Register user
curl -X POST https://api.mazhai.org/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","name":"Test User"}'

# Login
curl -X POST https://api.mazhai.org/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com"}'
```

### Load Testing

```bash
# Install Apache Bench
sudo apt install apache2-utils

# Test API endpoint
ab -n 1000 -c 10 https://api.mazhai.org/actuator/health

# Expected: 0% failed requests, <200ms average response time
```

---

## 📈 Scaling Strategy

### Horizontal Scaling

When traffic grows:

1. **Add more API nodes** behind a load balancer
2. **Database replication**: PostgreSQL read replicas
3. **Redis cluster**: For distributed caching
4. **CDN**: Cloudflare caches static assets

### Vertical Scaling

Upgrade server resources:
- CPU: 4 cores → 8 cores
- RAM: 8GB → 16GB
- Storage: SSD with higher IOPS

---

## 🔧 Maintenance

### Database Backups

```bash
# Daily backup script
#!/bin/bash
pg_dump -U mazhai_user mazhai > /backups/mazhai_$(date +%Y%m%d).sql

# Compress
gzip /backups/mazhai_$(date +%Y%m%d).sql

# Upload to S3
aws s3 cp /backups/mazhai_$(date +%Y%m%d).sql.gz s3://mazhai-backups/
```

### Log Rotation

```bash
# /etc/logrotate.d/mazhai-api
/var/log/mazhai/*.log {
    daily
    rotate 14
    compress
    delaycompress
    notifempty
    create 0640 mazhai mazhai
    sharedscripts
    postrotate
        systemctl reload mazhai-api
    endscript
}
```

### Updates

```bash
# Update backend
cd server
git pull
./mvnw clean package
sudo systemctl restart mazhai-api

# Update frontend
cd web
git pull
vercel --prod
```

---

## 🆘 Troubleshooting

### Frontend Not Loading

1. Check Vercel deployment status
2. Verify DNS records
3. Check browser console for errors
4. Verify API_URL environment variable

### Backend Connection Issues

1. Check Cloudflare Tunnel status: `sudo cloudflared service status`
2. Verify Spring Boot is running: `sudo systemctl status mazhai-api`
3. Check logs: `sudo journalctl -u mazhai-api -n 100`
4. Test local connection: `curl http://localhost:8080/api/actuator/health`

### Database Connection Failures

1. Check PostgreSQL is running: `sudo systemctl status postgresql`
2. Verify credentials in application.yml
3. Test connection: `psql -h node3-ip -U mazhai_user -d mazhai`
4. Check firewall rules

---

## 📞 Support

For deployment issues:
- Check logs first
- Review this guide
- Contact: support@mazhai.org

---

**Deployment completed! 🎉**

Your Mazhai.org system is now live and serving users globally with privacy-first architecture.
