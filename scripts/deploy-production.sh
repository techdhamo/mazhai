#!/bin/bash
# Mazhai Production Deployment Script
# Deploys complete stack with monitoring and Cloudflare tunnel

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

# Banner
echo -e "${BLUE}"
cat << "EOF"
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║   🚀 MAZHAI - Production Deployment                      ║
║   Complete Stack with Monitoring & Cloudflare            ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
EOF
echo -e "${NC}"

cd "$PROJECT_ROOT"

# Check prerequisites
echo -e "${YELLOW}📋 Checking prerequisites...${NC}"

if ! command -v docker &> /dev/null; then
    echo -e "${RED}❌ Docker not found${NC}"
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo -e "${RED}❌ Docker Compose not found${NC}"
    exit 1
fi

echo -e "${GREEN}✓ Docker and Docker Compose installed${NC}"

# Check environment file
if [ ! -f ".env" ]; then
    echo -e "${YELLOW}⚠️  .env file not found. Creating from template...${NC}"
    cp .env.production .env
    echo -e "${RED}❌ Please edit .env file with your configuration${NC}"
    echo -e "${YELLOW}   Required: POSTGRES_PASSWORD, JWT_SECRET, CLOUDFLARE_TUNNEL_TOKEN${NC}"
    exit 1
fi

# Load environment variables
set -a
source .env
set +a

# Validate required variables
REQUIRED_VARS=("POSTGRES_PASSWORD" "JWT_SECRET" "CLOUDFLARE_TUNNEL_TOKEN")
MISSING_VARS=()

for var in "${REQUIRED_VARS[@]}"; do
    if [ -z "${!var}" ] || [ "${!var}" = "CHANGE_ME_SECURE_PASSWORD" ] || [ "${!var}" = "YOUR_CLOUDFLARE_TUNNEL_TOKEN_HERE" ]; then
        MISSING_VARS+=("$var")
    fi
done

if [ ${#MISSING_VARS[@]} -ne 0 ]; then
    echo -e "${RED}❌ Missing or invalid environment variables:${NC}"
    printf '   - %s\n' "${MISSING_VARS[@]}"
    exit 1
fi

echo -e "${GREEN}✓ Environment variables validated${NC}"

# Create required directories
echo -e "${YELLOW}📁 Creating required directories...${NC}"
mkdir -p backups
mkdir -p docker/nginx/ssl
mkdir -p docker/grafana/dashboards
mkdir -p docker/grafana/datasources
mkdir -p docker/prometheus/rules

# Generate self-signed SSL certificate if not exists
if [ ! -f "docker/nginx/ssl/cert.pem" ]; then
    echo -e "${YELLOW}🔐 Generating self-signed SSL certificate...${NC}"
    openssl req -x509 -nodes -days 365 -newkey rsa:2048 \
        -keyout docker/nginx/ssl/key.pem \
        -out docker/nginx/ssl/cert.pem \
        -subj "/C=IN/ST=Karnataka/L=Bangalore/O=Mazhai/CN=mazhai.dev" \
        2>/dev/null
    echo -e "${GREEN}✓ SSL certificate generated${NC}"
fi

# Pull latest images
echo -e "${YELLOW}📥 Pulling latest images...${NC}"
docker-compose -f docker-compose.production.yml pull

# Build custom images
echo -e "${YELLOW}🏗️  Building custom images...${NC}"
docker-compose -f docker-compose.production.yml build --parallel

# Stop existing containers
echo -e "${YELLOW}🛑 Stopping existing containers...${NC}"
docker-compose -f docker-compose.production.yml down

# Start services
echo -e "${YELLOW}🚀 Starting services...${NC}"
docker-compose -f docker-compose.production.yml up -d

# Wait for services to be healthy
echo -e "${YELLOW}⏳ Waiting for services to be healthy...${NC}"
sleep 10

# Health checks
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}🏥 Running health checks...${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"

check_service() {
    local name=$1
    local url=$2
    local max_attempts=30
    local attempt=1
    
    while [ $attempt -le $max_attempts ]; do
        if curl -sf "$url" > /dev/null 2>&1; then
            echo -e "  ${GREEN}✓${NC} $name"
            return 0
        fi
        sleep 2
        ((attempt++))
    done
    
    echo -e "  ${RED}✗${NC} $name (timeout)"
    return 1
}

echo ""
check_service "PostgreSQL" "http://localhost:5432" || true
check_service "Redis" "http://localhost:6379" || true
check_service "MEAF Service" "http://localhost:8080/api/actuator/health"
check_service "Frontend" "http://localhost:3000"
check_service "Nginx" "http://localhost:80/health"
check_service "Prometheus" "http://localhost:9090/-/healthy"
check_service "Grafana" "http://localhost:3001/api/health"
check_service "Loki" "http://localhost:3100/ready"

# Show container status
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}📊 Container Status${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""
docker-compose -f docker-compose.production.yml ps

# Show resource usage
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}💾 Resource Usage${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""
docker stats --no-stream --format "table {{.Name}}\t{{.CPUPerc}}\t{{.MemUsage}}\t{{.NetIO}}"

# Display access information
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${GREEN}✅ Deployment Complete!${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""
echo -e "${YELLOW}🌐 Access Points:${NC}"
echo "  Application:    http://localhost"
echo "  API:            http://localhost/api"
echo "  Prometheus:     http://localhost:9090"
echo "  Grafana:        http://localhost:3001"
echo "  Loki:           http://localhost:3100"
echo ""
echo -e "${YELLOW}🔐 Credentials:${NC}"
echo "  Grafana:        admin / ${GRAFANA_PASSWORD}"
echo ""
echo -e "${YELLOW}☁️  Cloudflare Tunnel:${NC}"
echo "  Status:         Check Cloudflare dashboard"
echo "  Public URL:     https://your-tunnel.trycloudflare.com"
echo ""
echo -e "${YELLOW}📊 Monitoring:${NC}"
echo "  View logs:      docker-compose -f docker-compose.production.yml logs -f"
echo "  Stop services:  docker-compose -f docker-compose.production.yml down"
echo "  Restart:        docker-compose -f docker-compose.production.yml restart"
echo ""
echo -e "${YELLOW}💾 Backups:${NC}"
echo "  Location:       ./backups/"
echo "  Schedule:       ${BACKUP_SCHEDULE} (cron format)"
echo "  Retention:      30 days"
echo ""
echo -e "${YELLOW}🔍 Next Steps:${NC}"
echo "  1. Configure Cloudflare Tunnel in dashboard"
echo "  2. Set up custom domain"
echo "  3. Configure Grafana dashboards"
echo "  4. Review Prometheus metrics"
echo "  5. Test application functionality"
echo ""
