# 🌐 Cloudflare Domain Setup for Mazhai

## Current Status

Your Mazhai deployment is currently accessible via **Cloudflare Tunnel subdomains**:

- ✅ **Frontend**: https://mazhai.org.ds3.world
- ✅ **API**: https://api.mazhai.org.ds3.world

These are working because they're routed through your existing `ds3-world-docker` tunnel.

---

## Why `mazhai.org` Doesn't Work

The error `DNS_PROBE_FINISHED_NXDOMAIN` means:
1. You don't own the domain `mazhai.org`, OR
2. The domain isn't added to your Cloudflare account, OR
3. The nameservers aren't pointing to Cloudflare

---

## Option 1: Use ds3.world Subdomains (Current - Working)

**No additional setup needed!** Your site is already live at:

```
Frontend:  https://mazhai.org.ds3.world
API:       https://api.mazhai.org.ds3.world
```

### Update Frontend Configuration

The API URL has been updated in `/Users/dhamo/lab/mazhai/web/.env.production`:
```bash
NEXT_PUBLIC_API_URL=https://api.mazhai.org.ds3.world
```

### Rebuild Frontend
```bash
cd /Users/dhamo/lab/mazhai/web
npm run build
# Restart Next.js dev server
```

---

## Option 2: Buy and Configure mazhai.org Domain

If you want to use `mazhai.org` as the actual domain:

### Step 1: Purchase Domain
Buy `mazhai.org` from a registrar:
- Namecheap
- GoDaddy
- Google Domains
- Cloudflare Registrar (recommended)

### Step 2: Add Domain to Cloudflare

1. **Login to Cloudflare Dashboard**: https://dash.cloudflare.com
2. **Add Site**: Click "Add a Site"
3. **Enter Domain**: `mazhai.org`
4. **Select Plan**: Free plan is fine
5. **Cloudflare will scan DNS records**

### Step 3: Update Nameservers

Cloudflare will give you 2 nameservers like:
```
ns1.cloudflare.com
ns2.cloudflare.com
```

Go to your domain registrar and update nameservers to these.

**Wait 24-48 hours** for DNS propagation.

### Step 4: Configure DNS in Cloudflare

Once the domain is active in Cloudflare:

```bash
# Route mazhai.org to tunnel
cloudflared tunnel route dns mazhai-api mazhai.org

# Route www.mazhai.org to tunnel
cloudflared tunnel route dns mazhai-api www.mazhai.org

# Route api.mazhai.org to tunnel
cloudflared tunnel route dns mazhai-api api.mazhai.org
```

### Step 5: Update Tunnel Config

Edit `/Users/dhamo/lab/mazhai/cloudflared/config.yml`:

```yaml
tunnel: d406a73a-bf0b-45a7-82a5-083e8db73564
credentials-file: /etc/cloudflared/d406a73a-bf0b-45a7-82a5-083e8db73564.json

ingress:
  # Direct domain routing (no .ds3.world)
  - hostname: mazhai.org
    service: http://host.docker.internal:3000
  
  - hostname: www.mazhai.org
    service: http://host.docker.internal:3000
  
  - hostname: api.mazhai.org
    service: http://host.docker.internal:8080
  
  - service: http_status:404
```

### Step 6: Restart Tunnel
```bash
docker-compose restart cloudflared
```

---

## Option 3: Use a Free Subdomain Service

If you don't want to buy a domain, use free services:

### Cloudflare Pages (Free)
- Deploy frontend to Cloudflare Pages
- Get free `*.pages.dev` domain
- Example: `mazhai.pages.dev`

### Vercel (Free)
- Deploy to Vercel
- Get free `*.vercel.app` domain
- Example: `mazhai.vercel.app`

### Custom Subdomain on ds3.world
Keep using `mazhai.org.ds3.world` - it's already working!

---

## Recommended Approach

**For Development/Testing**: Use `mazhai.org.ds3.world` (already working)

**For Production**: 
1. Buy `mazhai.org` domain (~$10-15/year)
2. Add to Cloudflare
3. Configure DNS routing
4. Update tunnel config

---

## Current Working URLs

Test your deployment now at:

```bash
# Frontend
curl https://mazhai.org.ds3.world

# API Health
curl https://api.mazhai.org.ds3.world/actuator/health

# API Registration
curl -X POST https://api.mazhai.org.ds3.world/auth/register \
  -H "Content-Type: application/json" \
  -d '{"email":"test@example.com","name":"Test User"}'
```

---

## DNS Propagation Check

If you do buy the domain, check propagation:
```bash
# Check nameservers
dig mazhai.org NS

# Check A records
dig mazhai.org A

# Check CNAME records
dig api.mazhai.org CNAME
```

---

## Summary

✅ **Working Now**: `https://mazhai.org.ds3.world`  
⏳ **Need to Buy**: `https://mazhai.org` (requires domain purchase)  
🆓 **Alternative**: Use Cloudflare Pages or Vercel for free domains

**Your Mazhai deployment is live and accessible via ds3.world subdomains!**
