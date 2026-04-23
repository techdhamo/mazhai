# DNS Configuration for Mazhai.org

## ✅ Current DNS Setup

Your DNS is **automatically configured** via Cloudflare Tunnel. No manual DNS records needed!

---

## 🌐 DNS Records (Auto-Configured)

When you ran these commands, Cloudflare automatically created the DNS records:

```bash
# Main domain
cloudflared tunnel route dns mazhai-production mazhai.org

# API subdomain
cloudflared tunnel route dns mazhai-production api.mazhai.org
```

### **What This Created:**

| Domain | Type | Value | Purpose |
|--------|------|-------|---------|
| `mazhai.org` | CNAME | `<tunnel-id>.cfargotunnel.com` | Frontend (Next.js) |
| `api.mazhai.org` | CNAME | `<tunnel-id>.cfargotunnel.com` | Backend API |

---

## 📋 Verify DNS Configuration

### **Check DNS Records**

```bash
# Check main domain
dig mazhai.org +short

# Check API subdomain
dig api.mazhai.org +short

# Should return Cloudflare IPs like:
# 104.21.x.x
# 172.67.x.x
```

### **Via Cloudflare Dashboard**

1. Go to https://dash.cloudflare.com
2. Select your **mazhai.org** domain
3. Click **DNS** → **Records**
4. You should see:
   - `mazhai.org` → CNAME → `<tunnel-id>.cfargotunnel.com`
   - `api.mazhai.org` → CNAME → `<tunnel-id>.cfargotunnel.com`

---

## 🔧 Additional Subdomains (Optional)

If you want to add more subdomains for metrics or Grafana:

### **Option 1: Via Command Line**

```bash
# Add metrics subdomain
cloudflared tunnel route dns mazhai-production metrics.mazhai.org

# Add Grafana subdomain
cloudflared tunnel route dns mazhai-production grafana.mazhai.org
```

### **Option 2: Via Cloudflare Dashboard**

1. Go to **DNS** → **Records**
2. Click **Add record**
3. Type: **CNAME**
4. Name: `metrics` (or `grafana`)
5. Target: `<your-tunnel-id>.cfargotunnel.com`
6. Proxy status: **Proxied** (orange cloud)
7. Click **Save**

---

## 🎯 Current Tunnel Configuration

Your tunnel config file (`cloudflare-tunnel-config.yml`) defines the routing:

```yaml
tunnel: f5f7ed9c-09cf-4188-b71c-ed40b18bed7f
credentials-file: /Users/dhamo/.cloudflared/f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.json

ingress:
  # Main application
  - hostname: mazhai.org
    service: http://localhost:3000
  
  # API backend
  - hostname: api.mazhai.org
    service: http://localhost:10200
  
  # Metrics (Prometheus)
  - hostname: metrics.mazhai.org
    service: http://localhost:9090
  
  # Grafana
  - hostname: grafana.mazhai.org
    service: http://localhost:3001
  
  # Catch-all
  - service: http_status:404
```

---

## ✅ DNS Propagation

### **How Long Does It Take?**

- **Cloudflare DNS:** Instant to 2 minutes
- **Global Propagation:** 2-5 minutes
- **Full Propagation:** Up to 24 hours (rare)

### **Check Propagation Status**

```bash
# Check from different DNS servers
dig @1.1.1.1 mazhai.org +short      # Cloudflare DNS
dig @8.8.8.8 mazhai.org +short      # Google DNS
dig @208.67.222.222 mazhai.org +short  # OpenDNS

# Check globally
# Visit: https://www.whatsmydns.net/#CNAME/mazhai.org
```

### **Clear DNS Cache (if needed)**

**macOS:**
```bash
sudo dscacheutil -flushcache
sudo killall -HUP mDNSResponder
```

**Linux:**
```bash
sudo systemd-resolve --flush-caches
```

**Windows:**
```cmd
ipconfig /flushdns
```

---

## 🔐 SSL/TLS Configuration

### **Automatic SSL (No Action Needed)**

Cloudflare automatically provides:
- ✅ Free SSL/TLS certificates
- ✅ Auto-renewal
- ✅ HTTPS redirect
- ✅ TLS 1.3 support

### **SSL/TLS Mode (Recommended)**

In Cloudflare Dashboard:
1. Go to **SSL/TLS** → **Overview**
2. Set mode to: **Full** or **Full (strict)**
   - **Full:** Encrypts between visitor and Cloudflare, and Cloudflare and your server
   - **Flexible:** Only encrypts between visitor and Cloudflare (not recommended)

---

## 🎯 Required DNS Records Summary

### **Minimum Required (Already Configured):**

```
mazhai.org          CNAME   <tunnel-id>.cfargotunnel.com   (Proxied)
api.mazhai.org      CNAME   <tunnel-id>.cfargotunnel.com   (Proxied)
```

### **Optional (For Monitoring):**

```
metrics.mazhai.org  CNAME   <tunnel-id>.cfargotunnel.com   (Proxied)
grafana.mazhai.org  CNAME   <tunnel-id>.cfargotunnel.com   (Proxied)
```

---

## 🚨 Troubleshooting DNS Issues

### **Issue: Domain Not Resolving**

**Check 1: Verify tunnel is running**
```bash
ps aux | grep cloudflared
```

**Check 2: Verify DNS record exists**
```bash
dig mazhai.org +short
# Should return Cloudflare IPs
```

**Check 3: Check Cloudflare Dashboard**
- Ensure domain is active
- Ensure nameservers point to Cloudflare
- Ensure DNS records are proxied (orange cloud)

### **Issue: SSL Certificate Error**

**Solution:**
1. Go to Cloudflare Dashboard → **SSL/TLS**
2. Set to **Full** mode
3. Wait 1-2 minutes for certificate provisioning

### **Issue: 522 Error (Connection Timed Out)**

**Solution:**
1. Ensure tunnel is running: `docker ps --filter "name=cloudflared"`
2. Check backend is running: `curl http://localhost:10200/api/actuator/health`
3. Restart tunnel: `docker-compose -f docker-compose.mazhai-org.yml restart`

---

## 📊 DNS Status Check Commands

```bash
# Quick status check
echo "=== DNS Status ===" && \
dig mazhai.org +short && \
dig api.mazhai.org +short && \
echo "=== Tunnel Status ===" && \
ps aux | grep cloudflared | grep -v grep && \
echo "=== Services Status ===" && \
docker ps --filter "name=mazhai" --format "{{.Names}}: {{.Status}}"
```

---

## ✅ Summary

**No additional DNS configuration needed!**

Your DNS is already configured via Cloudflare Tunnel:
- ✅ `mazhai.org` → Frontend (port 3000)
- ✅ `api.mazhai.org` → Backend (port 10200)
- ✅ SSL/TLS automatic
- ✅ DDoS protection active
- ✅ Global CDN enabled

**Just wait 2-5 minutes for DNS propagation, then access:**
- https://mazhai.org
- https://api.mazhai.org

---

**Your DNS is fully configured and operational! 🚀**
