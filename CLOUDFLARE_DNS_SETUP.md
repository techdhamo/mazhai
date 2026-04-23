# Cloudflare Proxy DNS Configuration for Mazhai.org

## 🚨 Missing Configuration Detected

Your Cloudflare Tunnel DNS records need to be properly configured with proxy enabled.

---

## 📋 Required DNS Records

You need to add these DNS records in your **Cloudflare Dashboard**:

### **Step-by-Step Instructions**

1. **Go to Cloudflare Dashboard**
   - Visit: https://dash.cloudflare.com
   - Select your **mazhai.org** domain

2. **Navigate to DNS Settings**
   - Click **DNS** in the left sidebar
   - Click **Records** tab

3. **Add/Verify These Records**

---

### **Record 1: Root Domain (mazhai.org)**

| Field | Value |
|-------|-------|
| **Type** | CNAME |
| **Name** | `@` (or `mazhai.org`) |
| **Target** | `f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.cfargotunnel.com` |
| **Proxy status** | ✅ **Proxied** (Orange cloud icon) |
| **TTL** | Auto |

**Important:** Make sure the cloud icon is **ORANGE** (Proxied), not gray!

---

### **Record 2: API Subdomain (api.mazhai.org)**

| Field | Value |
|-------|-------|
| **Type** | CNAME |
| **Name** | `api` |
| **Target** | `f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.cfargotunnel.com` |
| **Proxy status** | ✅ **Proxied** (Orange cloud icon) |
| **TTL** | Auto |

---

### **Record 3: Wildcard (Optional - *.mazhai.org)**

| Field | Value |
|-------|-------|
| **Type** | CNAME |
| **Name** | `*` |
| **Target** | `f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.cfargotunnel.com` |
| **Proxy status** | ✅ **Proxied** (Orange cloud icon) |
| **TTL** | Auto |

This allows any subdomain (metrics.mazhai.org, grafana.mazhai.org, etc.) to work automatically.

---

## 🔧 Alternative: Use Cloudflared CLI

If you prefer command line, the DNS routing should have been created automatically. Verify with:

```bash
# Check tunnel info
cloudflared tunnel info mazhai-production

# List tunnel routes
cloudflared tunnel route dns list
```

If routes are missing, add them:

```bash
# Add root domain
cloudflared tunnel route dns mazhai-production mazhai.org

# Add API subdomain
cloudflared tunnel route dns mazhai-production api.mazhai.org

# Add metrics subdomain (optional)
cloudflared tunnel route dns mazhai-production metrics.mazhai.org

# Add Grafana subdomain (optional)
cloudflared tunnel route dns mazhai-production grafana.mazhai.org
```

---

## ✅ Verify Configuration

### **1. Check DNS Records in Dashboard**

Go to: https://dash.cloudflare.com → **mazhai.org** → **DNS** → **Records**

You should see:

```
Type    Name    Content                                              Proxy Status
CNAME   @       f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.cfargotunnel.com   Proxied 🟠
CNAME   api     f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.cfargotunnel.com   Proxied 🟠
```

### **2. Test DNS Resolution**

```bash
# Should return Cloudflare IPs (not your tunnel ID)
dig mazhai.org +short
# Expected: 104.21.x.x or 172.67.x.x

dig api.mazhai.org +short
# Expected: 104.21.x.x or 172.67.x.x
```

### **3. Test HTTPS Access**

```bash
# Test frontend
curl -I https://mazhai.org

# Test backend API
curl https://api.mazhai.org/api/actuator/health
```

---

## 🔐 SSL/TLS Settings

### **Required SSL/TLS Configuration**

1. Go to **SSL/TLS** → **Overview**
2. Set encryption mode to: **Full** or **Full (strict)**
   - ✅ **Full (strict)** - Recommended (requires valid cert on origin)
   - ✅ **Full** - Encrypts end-to-end (accepts self-signed certs)
   - ❌ **Flexible** - Only encrypts to Cloudflare (not recommended)

3. Go to **SSL/TLS** → **Edge Certificates**
   - ✅ Enable **Always Use HTTPS**
   - ✅ Enable **Automatic HTTPS Rewrites**
   - ✅ Minimum TLS Version: **TLS 1.2** or higher

---

## 🌐 Cloudflare Tunnel Configuration

Your tunnel config (`cloudflare-tunnel-config.yml`) should match:

```yaml
tunnel: f5f7ed9c-09cf-4188-b71c-ed40b18bed7f
credentials-file: /Users/dhamo/.cloudflared/f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.json

ingress:
  # Main application (Frontend)
  - hostname: mazhai.org
    service: http://localhost:3000
    originRequest:
      noTLSVerify: true
  
  # API backend
  - hostname: api.mazhai.org
    service: http://localhost:10200
    originRequest:
      noTLSVerify: true
  
  # Metrics (Prometheus) - Optional
  - hostname: metrics.mazhai.org
    service: http://localhost:9090
    originRequest:
      noTLSVerify: true
  
  # Grafana - Optional
  - hostname: grafana.mazhai.org
    service: http://localhost:3001
    originRequest:
      noTLSVerify: true
  
  # Catch-all rule (required)
  - service: http_status:404
```

---

## 🚨 Common Issues & Fixes

### **Issue 1: DNS Not Resolving**

**Symptom:** `dig mazhai.org` returns nothing or wrong IPs

**Fix:**
1. Verify DNS records exist in Cloudflare Dashboard
2. Ensure records are **Proxied** (orange cloud)
3. Wait 2-5 minutes for propagation
4. Clear local DNS cache:
   ```bash
   sudo dscacheutil -flushcache
   sudo killall -HUP mDNSResponder
   ```

### **Issue 2: 522 Error (Connection Timed Out)**

**Symptom:** Browser shows "Error 522: Connection timed out"

**Fix:**
1. Verify tunnel is running:
   ```bash
   ps aux | grep cloudflared
   ```
2. Restart tunnel if needed:
   ```bash
   docker-compose -f docker-compose.mazhai-org.yml restart
   ```
3. Check backend is running:
   ```bash
   curl http://localhost:10200/api/actuator/health
   ```

### **Issue 3: SSL Certificate Error**

**Symptom:** Browser shows SSL/TLS certificate error

**Fix:**
1. Go to Cloudflare Dashboard → **SSL/TLS** → **Overview**
2. Change mode to **Full** (not Flexible)
3. Wait 1-2 minutes for certificate provisioning

### **Issue 4: Proxy Status is Gray (DNS Only)**

**Symptom:** Cloud icon is gray instead of orange

**Fix:**
1. Click on the DNS record in Cloudflare Dashboard
2. Toggle **Proxy status** to **Proxied** (orange cloud)
3. Click **Save**

---

## 📊 Complete Setup Checklist

- [ ] **DNS Records Created**
  - [ ] `mazhai.org` → CNAME → `<tunnel-id>.cfargotunnel.com` (Proxied)
  - [ ] `api.mazhai.org` → CNAME → `<tunnel-id>.cfargotunnel.com` (Proxied)

- [ ] **Proxy Status**
  - [ ] All DNS records show **orange cloud** (Proxied)
  - [ ] Not gray cloud (DNS only)

- [ ] **SSL/TLS Settings**
  - [ ] Encryption mode: **Full** or **Full (strict)**
  - [ ] Always Use HTTPS: **Enabled**
  - [ ] Automatic HTTPS Rewrites: **Enabled**

- [ ] **Tunnel Running**
  - [ ] Cloudflared process active
  - [ ] 4 connections to Cloudflare edge
  - [ ] Backend running on port 10200
  - [ ] Frontend running on port 3000

- [ ] **Testing**
  - [ ] `dig mazhai.org` returns Cloudflare IPs
  - [ ] `curl https://mazhai.org` returns 200 OK
  - [ ] `curl https://api.mazhai.org/api/actuator/health` works

---

## 🎯 Quick Fix Commands

```bash
# 1. Verify tunnel is running
ps aux | grep cloudflared | grep -v grep

# 2. Check DNS resolution
dig mazhai.org +short
dig api.mazhai.org +short

# 3. Test local services
curl http://localhost:3000
curl http://localhost:10200/api/actuator/health

# 4. Test public URLs (after DNS setup)
curl -I https://mazhai.org
curl https://api.mazhai.org/api/actuator/health

# 5. Restart tunnel if needed
docker-compose -f docker-compose.mazhai-org.yml restart
```

---

## 📞 Next Steps

1. **Go to Cloudflare Dashboard**: https://dash.cloudflare.com
2. **Add/Verify DNS Records** as shown above
3. **Enable Proxy** (orange cloud) for all records
4. **Set SSL/TLS to Full** mode
5. **Wait 2-5 minutes** for DNS propagation
6. **Test**: Visit https://mazhai.org

---

## 🔗 Useful Links

- **Cloudflare Dashboard**: https://dash.cloudflare.com
- **Tunnel Documentation**: https://developers.cloudflare.com/cloudflare-one/connections/connect-apps/
- **DNS Propagation Checker**: https://www.whatsmydns.net/#CNAME/mazhai.org

---

**Your Tunnel ID:** `f5f7ed9c-09cf-4188-b71c-ed40b18bed7f`

**Target for DNS Records:** `f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.cfargotunnel.com`

---

**Once DNS records are added with proxy enabled, your site will be live at https://mazhai.org! 🚀**
