#!/bin/bash
# Mazhai Cloudflare Tunnel Setup Script

echo "🌧️ Setting up Cloudflare Tunnel for Mazhai.org"
echo "=============================================="

# Step 1: Create a new tunnel for Mazhai
echo ""
echo "Step 1: Creating Cloudflare Tunnel..."
cloudflared tunnel create mazhai-api

# Step 2: Get the tunnel ID (will be displayed in output above)
echo ""
echo "Step 2: Note your tunnel ID from the output above"
echo "It will look like: Created tunnel mazhai-api with id XXXXXXXX-XXXX-XXXX-XXXX-XXXXXXXXXXXX"
echo ""
read -p "Enter your tunnel ID: " TUNNEL_ID

# Step 3: Create config file
echo ""
echo "Step 3: Creating tunnel configuration..."
mkdir -p ~/.cloudflared

cat > ~/.cloudflared/mazhai-config.yml <<EOF
tunnel: $TUNNEL_ID
credentials-file: $HOME/.cloudflared/$TUNNEL_ID.json

ingress:
  # Route api.mazhai.org to Spring Boot backend
  - hostname: api.mazhai.org
    service: http://localhost:8080
  
  # Catch-all rule (required)
  - service: http_status:404
EOF

echo "✅ Configuration created at ~/.cloudflared/mazhai-config.yml"

# Step 4: Route DNS
echo ""
echo "Step 4: Setting up DNS routing..."
cloudflared tunnel route dns mazhai-api api.mazhai.org

echo ""
echo "✅ DNS route created: api.mazhai.org → Tunnel $TUNNEL_ID"

# Step 5: Test the tunnel
echo ""
echo "Step 5: Testing tunnel (will run in foreground)..."
echo "Press Ctrl+C to stop, then run as service"
echo ""
cloudflared tunnel --config ~/.cloudflared/mazhai-config.yml run mazhai-api
