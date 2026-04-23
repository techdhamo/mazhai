# 🔒 Cloudflare SSL/TLS Configuration Fix

## Current Issue

You're getting `ERR_SSL_VERSION_OR_CIPHER_MISMATCH` when accessing `https://mazhai.org.ds3.world`.

**Root Cause**: Cloudflare's SSL/TLS settings are incompatible with the tunnel configuration.

---

## ✅ What's Working

- ✅ Next.js frontend running on `localhost:3000`
- ✅ Spring Boot API running on `localhost:8080`
- ✅ Cloudflare Tunnel (ds3-cloudflared-1) is connected with 4 active connections
- ✅ DNS records exist: `mazhai.org.ds3.world` → ds3 tunnel
- ✅ Tunnel config updated with Mazhai routes

---

## 🔧 Fix Required: Cloudflare Dashboard Settings

You need to update the SSL/TLS settings in your Cloudflare Dashboard for the `ds3.world` domain.

### Step 1: Login to Cloudflare Dashboard

1. Go to: https://dash.cloudflare.com
2. Select your `ds3.world` domain

### Step 2: Update SSL/TLS Settings

Navigate to: **SSL/TLS** → **Overview**

Change the SSL/TLS encryption mode to: **Flexible**

**Why?** Your local services (localhost:3000 and localhost:8080) use HTTP, not HTTPS. Flexible mode allows:
- Client → Cloudflare: HTTPS (encrypted)
- Cloudflare → Your Server: HTTP (local network)

### Step 3: Verify SSL/TLS Settings

Also check: **SSL/TLS** → **Edge Certificates**

Ensure:
- ✅ Always Use HTTPS: **OFF** (or it will force HTTPS on backend)
- ✅ Minimum TLS Version: **TLS 1.0** or **TLS 1.2**
- ✅ Opportunistic Encryption: **ON**
- ✅ TLS 1.3: **ON**

### Step 4: Wait for Propagation

SSL changes can take 1-5 minutes to propagate globally.

---

## 🧪 Test After Fix

Once you've changed the SSL settings:

```bash
# Test frontend
curl https://mazhai.org.ds3.world

# Test API
curl https://api.mazhai.org.ds3.world/actuator/health

# Test in browser
open https://mazhai.org.ds3.world
```

---

## 📊 Current Tunnel Configuration

**File**: `/Users/dhamo/lab/ds3/cloudflare-tunnel.yml`

```yaml
tunnel: ds3-world
credentials-file: /etc/cloudflared/cert.json

ingress:
  # DS3 main site
  - hostname: ds3.world
    service: http://app:3000
  
  # Mazhai frontend routes
  - hostname: mazhai.org.ds3.world
    service: http://host.docker.internal:3000
    originRequest:
      noTLSVerify: true
  
  - hostname: www.mazhai.org.ds3.world
    service: http://host.docker.internal:3000
    originRequest:
      noTLSVerify: true
  
  # Mazhai API route
  - hostname: api.mazhai.org.ds3.world
    service: http://host.docker.internal:8080
    originRequest:
      noTLSVerify: true
  
  # Catch-all
  - service: http_status:404
```

---

## 🎯 Alternative: Use Full SSL (Production Recommended)

If you want proper SSL end-to-end:

### Option 1: Add SSL to Local Services

1. **Generate self-signed certificates**:
   ```bash
   openssl req -x509 -newkey rsa:4096 -keyout key.pem -out cert.pem -days 365 -nodes
   ```

2. **Configure Next.js with HTTPS**:
   ```bash
   # In package.json
   "dev": "next dev --experimental-https"
   ```

3. **Configure Spring Boot with HTTPS**:
   ```yaml
   # application.yml
   server:
     ssl:
       enabled: true
       key-store: classpath:keystore.p12
       key-store-password: changeit
   ```

4. **Update tunnel config to use https://**:
   ```yaml
   - hostname: mazhai.org.ds3.world
     service: https://host.docker.internal:3000
   ```

5. **Change Cloudflare SSL to "Full"**

### Option 2: Use Cloudflare Origin Certificates

1. In Cloudflare Dashboard: **SSL/TLS** → **Origin Server**
2. Click **Create Certificate**
3. Download the certificate and private key
4. Install on your local services
5. Change Cloudflare SSL to **Full (strict)**

---

## 🚀 Quick Fix Summary

**Fastest solution** (for development):

1. Go to Cloudflare Dashboard → `ds3.world` → SSL/TLS
2. Change encryption mode to **Flexible**
3. Wait 2 minutes
4. Access `https://mazhai.org.ds3.world`

**Production solution**:

1. Add SSL certificates to your local services
2. Use **Full** or **Full (strict)** SSL mode
3. Better security end-to-end

---

## 📝 Current Service Status

```
✅ PostgreSQL:    localhost:5433 (Docker)
✅ Redis:         localhost:6379 (Docker)
✅ Spring Boot:   localhost:8080 (HTTP)
✅ Next.js:       localhost:3000 (HTTP)
✅ Tunnel:        ds3-cloudflared-1 (4 connections)
⚠️  Public URLs:  SSL configuration needed

Public URLs (after SSL fix):
- https://mazhai.org.ds3.world
- https://api.mazhai.org.ds3.world
```

---

## 🔍 Debugging

If it still doesn't work after changing SSL settings:

```bash
# Check tunnel logs
docker logs ds3-cloudflared-1 --tail 50

# Test local services
curl http://localhost:3000
curl http://localhost:8080/api/actuator/health

# Check DNS
dig mazhai.org.ds3.world +short

# Check SSL handshake
openssl s_client -connect mazhai.org.ds3.world:443 -servername mazhai.org.ds3.world
```

---

**The tunnel routing is correct. You just need to fix the Cloudflare SSL/TLS settings in the dashboard!**
