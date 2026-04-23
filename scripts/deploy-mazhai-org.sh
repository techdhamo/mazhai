#!/bin/bash
# Deploy Mazhai to mazhai.org via Cloudflare Tunnel
# This script starts all services and configures the tunnel

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}╔════════════════════════════════════════╗${NC}"
echo -e "${BLUE}║   Mazhai.org Production Deployment    ║${NC}"
echo -e "${BLUE}╚════════════════════════════════════════╝${NC}"
echo ""

# Check if running from correct directory
if [ ! -f "docker-compose.mazhai-org.yml" ]; then
    echo -e "${RED}❌ Error: Must run from mazhai root directory${NC}"
    exit 1
fi

# Check if .env exists
if [ ! -f ".env" ]; then
    echo -e "${YELLOW}⚠️  No .env file found. Creating from template...${NC}"
    cat > .env << 'EOF'
# Database
DB_PASSWORD=your_secure_password_here

# JWT
JWT_SECRET=your_jwt_secret_key_here

# Google OAuth
GOOGLE_CLIENT_ID=your_google_client_id

# Email (Gmail)
SMTP_HOST=smtp.gmail.com
SMTP_PORT=587
SMTP_USERNAME=your_email@gmail.com
SMTP_PASSWORD=your_app_password

# SMS (Twilio)
SMS_PROVIDER=twilio
SMS_API_KEY=your_twilio_account_sid
SMS_API_SECRET=your_twilio_auth_token
SMS_FROM_NUMBER=+1234567890

# Grafana
GRAFANA_PASSWORD=admin
EOF
    echo -e "${YELLOW}📝 Please edit .env file with your credentials${NC}"
    echo -e "${YELLOW}   Then run this script again${NC}"
    exit 1
fi

echo -e "${YELLOW}🐳 Starting Docker services...${NC}"
docker-compose -f docker-compose.mazhai-org.yml up -d

echo ""
echo -e "${YELLOW}⏳ Waiting for services to be healthy...${NC}"
sleep 10

# Check service health
echo -e "${YELLOW}🔍 Checking service health...${NC}"
docker-compose -f docker-compose.mazhai-org.yml ps

echo ""
echo -e "${YELLOW}📦 Building frontend...${NC}"
cd web
npm run build

echo ""
echo -e "${YELLOW}🚀 Starting frontend in production mode...${NC}"
npm start &
FRONTEND_PID=$!
cd ..

echo ""
echo -e "${GREEN}✅ All services started!${NC}"
echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo -e "${GREEN}Local URLs:${NC}"
echo -e "  Frontend:   ${BLUE}http://localhost:3000${NC}"
echo -e "  Backend:    ${BLUE}http://localhost:10200/api${NC}"
echo -e "  Prometheus: ${BLUE}http://localhost:9090${NC}"
echo -e "  Grafana:    ${BLUE}http://localhost:3001${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""

# Check if cloudflared is installed
if ! command -v cloudflared &> /dev/null; then
    echo -e "${YELLOW}⚠️  cloudflared not found. Installing...${NC}"
    brew install cloudflare/cloudflare/cloudflared
fi

echo ""
echo -e "${YELLOW}🌐 Cloudflare Tunnel Setup${NC}"
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
echo -e "To deploy to ${GREEN}mazhai.org${NC}, run these commands:"
echo ""
echo -e "${YELLOW}1. Login to Cloudflare:${NC}"
echo -e "   ${BLUE}cloudflared tunnel login${NC}"
echo ""
echo -e "${YELLOW}2. Create tunnel (if not exists):${NC}"
echo -e "   ${BLUE}cloudflared tunnel create mazhai-production${NC}"
echo ""
echo -e "${YELLOW}3. Route DNS:${NC}"
echo -e "   ${BLUE}cloudflared tunnel route dns mazhai-production mazhai.org${NC}"
echo -e "   ${BLUE}cloudflared tunnel route dns mazhai-production api.mazhai.org${NC}"
echo -e "   ${BLUE}cloudflared tunnel route dns mazhai-production metrics.mazhai.org${NC}"
echo -e "   ${BLUE}cloudflared tunnel route dns mazhai-production grafana.mazhai.org${NC}"
echo ""
echo -e "${YELLOW}4. Start tunnel:${NC}"
echo -e "   ${BLUE}cloudflared tunnel --config cloudflare-tunnel-config.yml run mazhai-production${NC}"
echo ""
echo -e "${BLUE}━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━━${NC}"
echo ""
echo -e "${GREEN}🎉 Deployment preparation complete!${NC}"
echo ""
echo -e "Press ${YELLOW}Ctrl+C${NC} to stop all services"

# Keep script running
wait $FRONTEND_PID
