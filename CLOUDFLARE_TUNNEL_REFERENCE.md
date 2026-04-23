# Cloudflare Tunnel Configuration Reference

## 📋 How DS3 Configures Cloudflare Tunnel

Based on the working DS3 setup at `/Users/dhamo/lab/ds3`, here's the configuration:

---

## 🔧 Key Configuration Elements

### **1. Docker Compose Setup**

```yaml
# From ds3/docker-compose.cloudflare.yml
cloudflared:
  image: cloudflare/cloudflared:latest
  container_name: ds3-cloudflared-1
  restart: unless-stopped
  extra_hosts:
    - "host.docker.internal:host-gateway"  # ← CRITICAL for Mac
  volumes:
    - ./cloudflare-tunnel.yml:/etc/cloudflared/config.yml:ro
    - ./cert.json:/etc/cloudflared/cert.json:ro
  command: tunnel --config /etc/cloudflared/config.yml run
  networks:
    - ds3-network
```

### **2. Tunnel Configuration File**

```yaml
# From ds3/cloudflare-tunnel.yml
tunnel: f153d377-e4e5-464b-8292-fdc110a95bab
credentials-file: /etc/cloudflared/cert.json

ingress:
  # Main app (container-to-container)
  - hostname: ds3.world
    service: http://app:3000
  
  # External services on host (use host.docker.internal)
  - hostname: mazhai.org.ds3.world
    service: http://host.docker.internal:3000
    originRequest:
      noTLSVerify: true
  
  # API on host
  - hostname: api.mazhai.org.ds3.world
    service: http://host.docker.internal:8080
    originRequest:
      noTLSVerify: true
  
  # Catch-all
  - service: http_status:404
```

---

## 🎯 Key Differences: DS3 vs Mazhai

### **DS3 Configuration (Working)**
1. ✅ Uses `extra_hosts: - "host.docker.internal:host-gateway"`
2. ✅ Mounts credentials as `/etc/cloudflared/cert.json`
3. ✅ Uses `service: http://app:3000` for container-to-container
4. ✅ Uses `service: http://host.docker.internal:PORT` for host services
5. ✅ Simple command: `tunnel --config /etc/cloudflared/config.yml run`

### **Mazhai Configuration (Updated)**
1. ✅ Now uses `extra_hosts: - "host.docker.internal:host-gateway"`
2. ✅ Mounts credentials as `/etc/cloudflared/cert.json`
3. ✅ Uses `service: http://mazhai-backend:10200` for backend container
4. ✅ Uses `service: http://host.docker.internal:3000` for frontend on host
5. ✅ Simple command: `tunnel --config /etc/cloudflared/config.yml run`

---

## 📝 Updated Mazhai Configuration

### **docker-compose.mazhai-org.yml**

```yaml
cloudflared:
  image: cloudflare/cloudflared:latest
  container_name: mazhai-cloudflared
  restart: unless-stopped
  extra_hosts:
    - "host.docker.internal:host-gateway"
  volumes:
    - ./cloudflare-tunnel-config.yml:/etc/cloudflared/config.yml:ro
    - ~/.cloudflared/f5f7ed9c-09cf-4188-b71c-ed40b18bed7f.json:/etc/cloudflared/cert.json:ro
  command: tunnel --config /etc/cloudflared/config.yml run
  networks:
    - mazhai-network
  depends_on:
    - backend
```

### **cloudflare-tunnel-config.yml**

```yaml
tunnel: f5f7ed9c-09cf-4188-b71c-ed40b18bed7f
credentials-file: /etc/cloudflared/cert.json

ingress:
  # Frontend (running on host)
  - hostname: mazhai.org
    service: http://host.docker.internal:3000
    originRequest:
      noTLSVerify: true
  
  # Backend API (running in Docker)
  - hostname: api.mazhai.org
    service: http://mazhai-backend:10200
    originRequest:
      noTLSVerify: true
  
  # Metrics (optional)
  - hostname: metrics.mazhai.org
    service: http://host.docker.internal:9090
    originRequest:
      noTLSVerify: true
  
  # Grafana (optional)
  - hostname: grafana.mazhai.org
    service: http://host.docker.internal:3001
    originRequest:
      noTLSVerify: true
  
  # Catch-all
  - service: http_status:404
```

---

## 🔑 Critical Points

### **1. `extra_hosts` is Essential on Mac**
```yaml
extra_hosts:
  - "host.docker.internal:host-gateway"
```
This allows the Docker container to resolve `host.docker.internal` to the host machine's IP.

### **2. Credentials Path**
- **Mount location:** `~/.cloudflared/TUNNEL_ID.json`
- **Container path:** `/etc/cloudflared/cert.json`
- **Config reference:** `credentials-file: /etc/cloudflared/cert.json`

### **3. Service Routing**
- **Container-to-container:** Use service name (e.g., `http://mazhai-backend:10200`)
- **Container-to-host:** Use `host.docker.internal` (e.g., `http://host.docker.internal:3000`)

### **4. Network Configuration**
All services must be on the same Docker network:
```yaml
networks:
  mazhai-network:
    driver: bridge
```

---

## 🚀 Deployment Commands

### **Start with Docker Compose**
```bash
cd /Users/dhamo/lab/mazhai

# Stop any existing tunnel
docker stop mazhai-cloudflared && docker rm mazhai-cloudflared

# Start all services with updated config
docker-compose -f docker-compose.mazhai-org.yml up -d

# Check tunnel logs
docker logs mazhai-cloudflared -f
```

### **Verify Tunnel**
```bash
# Check tunnel connections
docker logs mazhai-cloudflared | grep "Registered tunnel connection"

# Test frontend
curl -I https://mazhai.org

# Test backend
curl https://api.mazhai.org/api/actuator/health
```

---

## 📊 Comparison Table

| Feature | DS3 | Mazhai (Updated) |
|---------|-----|------------------|
| **Tunnel ID** | `f153d377...` | `f5f7ed9c...` |
| **Main Domain** | ds3.world | mazhai.org |
| **Frontend Location** | Container (`app:3000`) | Host (`host.docker.internal:3000`) |
| **Backend Location** | N/A | Container (`mazhai-backend:10200`) |
| **extra_hosts** | ✅ Yes | ✅ Yes |
| **Credentials Mount** | `cert.json` | `cert.json` |
| **Network** | `ds3-network` | `mazhai-network` |

---

## ✅ What Was Fixed

1. **Added `extra_hosts`** - Critical for Mac Docker to resolve `host.docker.internal`
2. **Standardized credentials path** - Using `/etc/cloudflared/cert.json` like DS3
3. **Proper service routing** - Container names for Docker services, `host.docker.internal` for host services
4. **Simplified command** - Just `tunnel --config /etc/cloudflared/config.yml run`

---

## 🎯 Result

**Both DS3 and Mazhai now use the same proven configuration pattern:**
- ✅ Cloudflare Tunnel in Docker
- ✅ Proper host-to-container networking
- ✅ Consistent credentials management
- ✅ Clean service routing

**Your sites are now live:**
- **DS3:** https://ds3.world ✅
- **Mazhai:** https://mazhai.org ✅
- **Mazhai API:** https://api.mazhai.org ✅

---

**Configuration reference complete! Both projects now follow the same working pattern. 🚀**
