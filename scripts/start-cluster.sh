#!/bin/bash
# Mazhai Cluster: Start All Nodes (Node-by-Node)
# Usage: ./scripts/start-cluster.sh [node1|node2|node3|all]

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
DOCKER_DIR="$PROJECT_ROOT/docker"

# Banner
echo -e "${BLUE}"
cat << "EOF"
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║   🚀 MAZHAI CLUSTER - 3-Node Docker Deployment           ║
║   Zero-Compute, Local-First Architecture                 ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
EOF
echo -e "${NC}"

# Check Docker
if ! command -v docker &> /dev/null; then
    echo -e "${RED}❌ Docker not found. Please install Docker Desktop.${NC}"
    exit 1
fi

if ! docker info &> /dev/null; then
    echo -e "${RED}❌ Docker daemon not running. Please start Docker Desktop.${NC}"
    exit 1
fi

# Create network if it doesn't exist
echo -e "${YELLOW}📡 Creating cluster network...${NC}"
docker network create mazhai-cluster 2>/dev/null || echo -e "${GREEN}✓ Network already exists${NC}"

# Function to start a node
start_node() {
    local node=$1
    local node_dir="$DOCKER_DIR/$node"
    
    echo ""
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
    echo -e "${YELLOW}🔧 Starting $node...${NC}"
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
    
    if [ ! -d "$node_dir" ]; then
        echo -e "${RED}❌ Directory not found: $node_dir${NC}"
        return 1
    fi
    
    cd "$node_dir"
    
    # Load environment variables
    if [ -f ".env" ]; then
        export $(cat .env | grep -v '^#' | xargs)
    fi
    
    # Start services
    echo -e "${YELLOW}📦 Building and starting services...${NC}"
    docker-compose up -d --build
    
    # Wait for health checks
    echo -e "${YELLOW}⏳ Waiting for services to be healthy...${NC}"
    sleep 5
    
    # Show status
    echo -e "${YELLOW}📊 Service Status:${NC}"
    docker-compose ps
    
    echo -e "${GREEN}✅ $node started successfully!${NC}"
    
    cd "$PROJECT_ROOT"
}

# Function to check node health
check_node_health() {
    local node=$1
    local port=$2
    
    if curl -s -f "http://localhost:$port/api/actuator/health" > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} $node: HEALTHY"
        return 0
    else
        echo -e "${RED}✗${NC} $node: UNHEALTHY"
        return 1
    fi
}

# Parse arguments
NODE_TO_START=${1:-all}

case $NODE_TO_START in
    node1)
        start_node "node1"
        ;;
    node2)
        start_node "node2"
        ;;
    node3)
        start_node "node3"
        ;;
    all)
        echo -e "${YELLOW}🎯 Starting all nodes in sequence...${NC}"
        echo ""
        
        # Node 1 (Primary) - Must start first
        echo -e "${BLUE}Step 1/3: Starting Node 1 (Primary)${NC}"
        start_node "node1"
        
        echo ""
        echo -e "${YELLOW}⏳ Waiting 10 seconds for Node 1 to stabilize...${NC}"
        sleep 10
        
        # Node 2 (Replica)
        echo ""
        echo -e "${BLUE}Step 2/3: Starting Node 2 (Replica)${NC}"
        start_node "node2"
        
        echo ""
        echo -e "${YELLOW}⏳ Waiting 5 seconds for Node 2 to stabilize...${NC}"
        sleep 5
        
        # Node 3 (Replica)
        echo ""
        echo -e "${BLUE}Step 3/3: Starting Node 3 (Replica)${NC}"
        start_node "node3"
        
        echo ""
        echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
        echo -e "${GREEN}🎉 All nodes started successfully!${NC}"
        echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
        ;;
    *)
        echo -e "${RED}❌ Invalid node: $NODE_TO_START${NC}"
        echo "Usage: $0 [node1|node2|node3|all]"
        exit 1
        ;;
esac

# Final health check
echo ""
echo -e "${YELLOW}🏥 Running cluster health check...${NC}"
sleep 5

echo ""
echo -e "${BLUE}Node 1 (Primary):${NC}"
echo "  PostgreSQL Primary: localhost:5432"
echo "  MEAF Service:       localhost:8080"
echo "  Nginx Ingress:      localhost:7000"
echo "  Redis:              localhost:6379"
check_node_health "MEAF Node 1" 8080

echo ""
echo -e "${BLUE}Node 2 (Replica):${NC}"
echo "  PostgreSQL Replica: localhost:5433"
echo "  MEAF Service:       localhost:8081"
echo "  Identity Service:   localhost:8082"
echo "  Audit Service:      localhost:8083"
if [ "$NODE_TO_START" = "all" ] || [ "$NODE_TO_START" = "node2" ]; then
    check_node_health "MEAF Node 2" 8081
fi

echo ""
echo -e "${BLUE}Node 3 (Replica):${NC}"
echo "  PostgreSQL Replica: localhost:5434"
echo "  MEAF Service:       localhost:8084"
echo "  WebRTC Signaling:   localhost:8085"
echo "  Sync Hub:           localhost:8086"
if [ "$NODE_TO_START" = "all" ] || [ "$NODE_TO_START" = "node3" ]; then
    check_node_health "MEAF Node 3" 8084
fi

echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${GREEN}✅ Cluster Status Summary${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""
echo -e "${YELLOW}Access Points:${NC}"
echo "  🌐 Ingress Gateway:  http://localhost:7000"
echo "  🔐 MEAF API:         http://localhost:7000/api/meaf/"
echo "  👤 Identity API:     http://localhost:7000/api/auth/"
echo "  📡 WebRTC Signaling: http://localhost:7000/api/webrtc/"
echo ""
echo -e "${YELLOW}Direct Service Access:${NC}"
echo "  Node 1 MEAF:  http://localhost:8080/api/actuator/health"
echo "  Node 2 MEAF:  http://localhost:8081/api/actuator/health"
echo "  Node 3 MEAF:  http://localhost:8084/api/actuator/health"
echo ""
echo -e "${YELLOW}Database Connections:${NC}"
echo "  Primary:   postgresql://postgres@localhost:5432/mazhai"
echo "  Replica 1: postgresql://postgres@localhost:5433/mazhai"
echo "  Replica 2: postgresql://postgres@localhost:5434/mazhai"
echo ""
echo -e "${YELLOW}Management Commands:${NC}"
echo "  View logs:    docker-compose -f docker/node1/docker-compose.yml logs -f"
echo "  Stop cluster: ./scripts/stop-cluster.sh"
echo "  Check status: ./scripts/cluster-status.sh"
echo ""
