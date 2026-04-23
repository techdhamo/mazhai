# 🌐 Cloudflare Tunnel Setup for Mazhai.org

## Current Situation

You have `cloudflared-1` running in the `ds3` Docker container. For Mazhai, we have **two options**:

---

## Option 1: Create Dedicated Tunnel for Mazhai (Recommended)

**Pros:**
- Clean separation between projects
- Independent configuration
- Easier to manage and debug
- Can run in Mazhai Docker Compose

**Setup:**

### Quick Setup (Automated Script)

```bash
cd /Users/dhamo/lab/mazhai
chmod +x cloudflare-tunnel-setup.sh
./cloudflare-tunnel-setup.sh
```

### Manual Setup

```bash
# 1. Create tunnel
cloudflared tunnel create mazhai-api

# 2. Note the tunnel ID from output
# Example: Created tunnel mazhai-api with id 12345678-1234-1234-1234-123456789012

# 3. Create config file
mkdir -p ~/.cloudflared
nano ~/.cloudflared/mazhai-config.yml
```

Add this configuration:
```yaml
tunnel: YOUR_TUNNEL_ID
credentials-file: /Users/dhamo/.cloudflared/YOUR_TUNNEL_ID.json

ingress:
  - hostname: api.mazhai.org
    service: http://localhost:8080
  - service: http_status:404
```

```bash
# 4. Route DNS
cloudflared tunnel route dns mazhai-api api.mazhai.org

# 5. Run tunnel
cloudflared tunnel --config ~/.cloudflared/mazhai-config.yml run mazhai-api
```

### Run as Docker Container

```bash
# Use the provided docker-compose.tunnel.yml
docker-compose -f docker-compose.tunnel.yml up -d
```

---

## Option 2: Reuse Existing ds3 Tunnel

**Pros:**
- No new tunnel needed
- Single tunnel for multiple services

**Cons:**
- Mixed configuration
- Harder to isolate issues

**Setup:**

Edit your existing ds3 cloudflared config (likely at `~/.cloudflared/config.yml`):

```yaml
tunnel: YOUR_DS3_TUNNEL_ID
credentials-file: /path/to/credentials.json

ingress:
  # Existing ds3 routes
  - hostname: your-existing-domain.com
    service: http://localhost:XXXX
  
  # Add Mazhai route
  - hostname: api.mazhai.org
    service: http://localhost:8080
  
  # Catch-all
  - service: http_status:404
```

Then:
```bash
# Route DNS
cloudflared tunnel route dns YOUR_DS3_TUNNEL_NAME api.mazhai.org

# Restart tunnel
docker restart cloudflared-1
```

---

## Recommended: Option 1 (Dedicated Tunnel)

For production deployment of Mazhai, I recommend **Option 1** because:

1. **Clean separation** - Mazhai has its own tunnel
2. **Independent scaling** - Can restart Mazhai tunnel without affecting ds3
3. **Better monitoring** - Separate logs and metrics
4. **Docker integration** - Can run in Mazhai's docker-compose

---

## DNS Configuration (Both Options)

In Cloudflare Dashboard:

1. Go to **DNS** settings for `mazhai.org`
2. Add CNAME record:
   - **Name**: `api`
   - **Target**: `YOUR_TUNNEL_ID.cfargotunnel.com`
   - **Proxy status**: Proxied (orange cloud)
3. Save

---

## Verify Tunnel is Working

```bash
# Check tunnel status
cloudflared tunnel info mazhai-api

# Test connection
curl https://api.mazhai.org/actuator/health
```

---

## Run Tunnel as System Service (Production)

### macOS (launchd)

Create `/Library/LaunchDaemons/com.cloudflare.mazhai.plist`:

```xml
<?xml version="1.0" encoding="UTF-8"?>
<!DOCTYPE plist PUBLIC "-//Apple//DTD PLIST 1.0//EN" "http://www.apple.com/DTDs/PropertyList-1.0.dtd">
<plist version="1.0">
<dict>
    <key>Label</key>
    <string>com.cloudflare.mazhai</string>
    <key>ProgramArguments</key>
    <array>
        <string>/opt/homebrew/bin/cloudflared</string>
        <string>tunnel</string>
        <string>--config</string>
        <string>/Users/dhamo/.cloudflared/mazhai-config.yml</string>
        <string>run</string>
        <string>mazhai-api</string>
    </array>
    <key>RunAtLoad</key>
    <true/>
    <key>KeepAlive</key>
    <true/>
</dict>
</plist>
```

```bash
# Load service
sudo launchctl load /Library/LaunchDaemons/com.cloudflare.mazhai.plist

# Check status
sudo launchctl list | grep cloudflare
```

### Linux (systemd)

```bash
sudo cloudflared service install
sudo systemctl enable cloudflared
sudo systemctl start cloudflared
sudo systemctl status cloudflared
```

---

## Troubleshooting

### Tunnel not connecting
```bash
# Check tunnel status
cloudflared tunnel info mazhai-api

# View logs
cloudflared tunnel --config ~/.cloudflared/mazhai-config.yml run mazhai-api
```

### DNS not resolving
```bash
# Check DNS propagation
dig api.mazhai.org

# Should show CNAME to cfargotunnel.com
```

### Backend not accessible
```bash
# Test local backend first
curl http://localhost:8080/api/actuator/health

# Then test through tunnel
curl https://api.mazhai.org/actuator/health
```

---

## Next Steps

1. **Choose Option 1 or 2** based on your preference
2. **Set up the tunnel** using the commands above
3. **Deploy Spring Boot backend** to localhost:8080
4. **Test the connection** end-to-end
5. **Deploy frontend** to Vercel with mazhai.org domain

---

**Recommendation: Go with Option 1 (dedicated tunnel) for cleaner architecture!**
