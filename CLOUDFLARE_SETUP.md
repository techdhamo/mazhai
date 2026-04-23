# Cloudflare Tunnel Setup for Mazhai

This guide explains how to set up Cloudflare Tunnel to expose your Mazhai deployment to the internet securely.

## Why Cloudflare Tunnel?

- ✅ **No Port Forwarding**: No need to open ports on your router
- ✅ **Free Tier**: Zero cost for basic usage
- ✅ **DDoS Protection**: Built-in Cloudflare protection
- ✅ **SSL/TLS**: Automatic HTTPS with Cloudflare certificates
- ✅ **Zero-Trust**: Secure access without exposing your home IP

## Prerequisites

1. Cloudflare account (free tier works)
2. Domain name (can use Cloudflare's free subdomain)
3. Docker installed

## Step 1: Create Cloudflare Tunnel

### Option A: Using Cloudflare Dashboard (Recommended)

1. **Login to Cloudflare Dashboard**
   - Go to https://dash.cloudflare.com/
   - Navigate to **Zero Trust** → **Access** → **Tunnels**

2. **Create a New Tunnel**
   - Click **Create a tunnel**
   - Name it: `mazhai-production`
   - Click **Save tunnel**

3. **Install Connector**
   - Select **Docker** as the connector type
   - Copy the tunnel token (starts with `eyJ...`)
   - Save this token - you'll need it for `.env`

4. **Configure Public Hostname**
   - Add a public hostname:
     - **Subdomain**: `mazhai` (or your choice)
     - **Domain**: Select your domain
     - **Service**: `http://nginx:80`
   - Click **Save**

### Option B: Using CLI

```bash
# Install cloudflared
brew install cloudflare/cloudflare/cloudflared

# Login
cloudflared tunnel login

# Create tunnel
cloudflared tunnel create mazhai-production

# Get tunnel ID and token
cloudflared tunnel token mazhai-production
```

## Step 2: Configure Environment

Add the tunnel token to your `.env` file:

```bash
# .env
CLOUDFLARE_TUNNEL_TOKEN=eyJhIjoiYWJjZGVmZ2hpamtsbW5vcHFyc3R1dnd4eXoxMjM0NTY3ODkwIiwidCI6IjEyMzQ1Njc4LWFiY2QtZWZnaC1pamtsLW1ub3BxcnN0dXZ3eCIsInMiOiJhYmNkZWZnaGlqa2xtbm9wcXJzdHV2d3h5ejEyMzQ1Njc4OTAifQ==
```

## Step 3: Deploy with Cloudflare Tunnel

```bash
# Deploy entire stack
./scripts/deploy-production.sh

# The cloudflared container will automatically connect
```

## Step 4: Verify Tunnel Connection

1. **Check Container Status**
   ```bash
   docker logs mazhai-cloudflared
   
   # Should show:
   # INF Connection registered connIndex=0
   # INF Registered tunnel connection
   ```

2. **Check Cloudflare Dashboard**
   - Go to **Zero Trust** → **Access** → **Tunnels**
   - Your tunnel should show **HEALTHY** status
   - Note the public URL

3. **Test Public Access**
   ```bash
   curl https://mazhai.yourdomain.com/health
   # Should return: healthy
   ```

## Step 5: Configure DNS (If Using Custom Domain)

If you're using your own domain:

1. **Add DNS Record** (Cloudflare Dashboard)
   - Type: `CNAME`
   - Name: `mazhai` (or `@` for root domain)
   - Target: `<tunnel-id>.cfargotunnel.com`
   - Proxy status: **Proxied** (orange cloud)

2. **Wait for DNS Propagation** (usually instant with Cloudflare)

## Architecture with Cloudflare Tunnel

```
User Browser
    ↓ HTTPS
Cloudflare Edge Network
    ↓ Encrypted Tunnel
cloudflared Container (Your Server)
    ↓ HTTP
Nginx Reverse Proxy
    ↓
Frontend (Next.js) + Backend (Spring Boot)
```

## Security Configuration

### Enable Access Policies (Optional)

Protect your application with Cloudflare Access:

1. **Go to Zero Trust** → **Access** → **Applications**
2. **Add an application**
   - Name: `Mazhai Production`
   - Domain: `mazhai.yourdomain.com`
3. **Add Policy**
   - Policy name: `Allow Admins`
   - Action: `Allow`
   - Include: `Emails ending in @yourdomain.com`
4. **Save**

Now users must authenticate via Cloudflare before accessing your app.

### Enable WAF Rules

1. **Go to Security** → **WAF**
2. **Enable Managed Rules**
   - OWASP Core Ruleset
   - Cloudflare Managed Ruleset
3. **Create Custom Rules** (optional)
   - Block specific countries
   - Rate limiting
   - Bot protection

## Monitoring

### View Tunnel Metrics

```bash
# Cloudflare Dashboard
Zero Trust → Access → Tunnels → mazhai-production → Metrics

# Shows:
# - Request count
# - Data transfer
# - Connection status
# - Errors
```

### View Container Logs

```bash
# Real-time logs
docker logs -f mazhai-cloudflared

# Last 100 lines
docker logs --tail 100 mazhai-cloudflared
```

## Troubleshooting

### Tunnel Shows "Unhealthy"

```bash
# Check container is running
docker ps | grep cloudflared

# Check logs for errors
docker logs mazhai-cloudflared

# Restart container
docker restart mazhai-cloudflared
```

### Connection Timeout

```bash
# Verify nginx is accessible from cloudflared container
docker exec mazhai-cloudflared wget -O- http://nginx:80/health

# Should return: healthy
```

### Invalid Token Error

```bash
# Regenerate token in Cloudflare Dashboard
# Update .env file
# Restart deployment
docker-compose -f docker-compose.production.yml restart cloudflared
```

## Advanced Configuration

### Multiple Tunnels for High Availability

Create multiple tunnels for redundancy:

```yaml
# docker-compose.production.yml
cloudflared-1:
  image: cloudflare/cloudflared:latest
  command: tunnel --no-autoupdate run --token ${CLOUDFLARE_TUNNEL_TOKEN_1}

cloudflared-2:
  image: cloudflare/cloudflared:latest
  command: tunnel --no-autoupdate run --token ${CLOUDFLARE_TUNNEL_TOKEN_2}
```

### Custom Configuration File

Create `config.yml` for advanced settings:

```yaml
tunnel: <tunnel-id>
credentials-file: /etc/cloudflared/credentials.json

ingress:
  - hostname: mazhai.yourdomain.com
    service: http://nginx:80
  - hostname: api.mazhai.yourdomain.com
    service: http://meaf-service:8080
  - service: http_status:404
```

## Cost Optimization

Cloudflare Tunnel is **FREE** for:
- Unlimited bandwidth
- Unlimited requests
- Basic DDoS protection
- SSL/TLS certificates

Paid features (optional):
- Advanced WAF rules: $20/month
- Load balancing: $5/month
- Argo Smart Routing: $5/month + $0.10/GB

## Production Checklist

- [ ] Tunnel created and connected
- [ ] Custom domain configured
- [ ] DNS records updated
- [ ] SSL/TLS verified (HTTPS working)
- [ ] Access policies configured (if needed)
- [ ] WAF rules enabled
- [ ] Monitoring set up
- [ ] Backup tunnel created (optional)
- [ ] Rate limiting configured
- [ ] Logs being collected

## Support

- **Cloudflare Docs**: https://developers.cloudflare.com/cloudflare-one/connections/connect-apps/
- **Community**: https://community.cloudflare.com/
- **Status**: https://www.cloudflarestatus.com/

## Example: Complete Setup

```bash
# 1. Create tunnel in Cloudflare Dashboard
# 2. Copy tunnel token

# 3. Update .env
echo "CLOUDFLARE_TUNNEL_TOKEN=eyJ..." >> .env

# 4. Deploy
./scripts/deploy-production.sh

# 5. Verify
curl https://mazhai.yourdomain.com/health

# 6. Check logs
docker logs -f mazhai-cloudflared

# Output:
# INF Connection registered connIndex=0
# INF Registered tunnel connection
```

Your Mazhai deployment is now publicly accessible via Cloudflare Tunnel! 🎉
