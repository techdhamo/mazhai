#!/bin/bash
# Mazhai Cluster: Status Check for All Nodes

set -e

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
BLUE='\033[0;34m'
NC='\033[0m'

echo -e "${BLUE}"
cat << "EOF"
╔═══════════════════════════════════════════════════════════╗
║                                                           ║
║   📊 MAZHAI CLUSTER - Status Dashboard                   ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
EOF
echo -e "${NC}"

# Function to check service health
check_service() {
    local name=$1
    local url=$2
    
    if curl -s -f "$url" > /dev/null 2>&1; then
        echo -e "  ${GREEN}✓${NC} $name"
        return 0
    else
        echo -e "  ${RED}✗${NC} $name"
        return 1
    fi
}

# Function to get container status
get_container_status() {
    local container=$1
    
    if docker ps --filter "name=$container" --format "{{.Status}}" | grep -q "Up"; then
        echo -e "${GREEN}UP${NC}"
    elif docker ps -a --filter "name=$container" --format "{{.Status}}" | grep -q "Exited"; then
        echo -e "${RED}DOWN${NC}"
    else
        echo -e "${YELLOW}NOT FOUND${NC}"
    fi
}

# Container Status
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}🐳 Container Status${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""

echo -e "${BLUE}Node 1 (Primary):${NC}"
echo -e "  PostgreSQL:    $(get_container_status 'mazhai-postgres-node1')"
echo -e "  MEAF Service:  $(get_container_status 'mazhai-meaf-node1')"
echo -e "  Nginx Ingress: $(get_container_status 'mazhai-ingress-node1')"
echo -e "  Redis:         $(get_container_status 'mazhai-redis-node1')"

echo ""
echo -e "${BLUE}Node 2 (Replica):${NC}"
echo -e "  PostgreSQL:       $(get_container_status 'mazhai-postgres-node2')"
echo -e "  MEAF Service:     $(get_container_status 'mazhai-meaf-node2')"
echo -e "  Identity Service: $(get_container_status 'mazhai-identity-node2')"
echo -e "  Audit Service:    $(get_container_status 'mazhai-audit-node2')"

echo ""
echo -e "${BLUE}Node 3 (Replica):${NC}"
echo -e "  PostgreSQL:       $(get_container_status 'mazhai-postgres-node3')"
echo -e "  MEAF Service:     $(get_container_status 'mazhai-meaf-node3')"
echo -e "  WebRTC Signaling: $(get_container_status 'mazhai-webrtc-node3')"
echo -e "  Sync Hub:         $(get_container_status 'mazhai-sync-node3')"

# Service Health Checks
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}🏥 Service Health Checks${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""

echo -e "${BLUE}MEAF Services:${NC}"
check_service "Node 1 (8080)" "http://localhost:8080/api/actuator/health"
check_service "Node 2 (8081)" "http://localhost:8081/api/actuator/health"
check_service "Node 3 (8084)" "http://localhost:8084/api/actuator/health"

echo ""
echo -e "${BLUE}Ingress Gateway:${NC}"
check_service "Nginx (7000)" "http://localhost:7000/health"

echo ""
echo -e "${BLUE}Database Connections:${NC}"
if pg_isready -h localhost -p 5432 > /dev/null 2>&1; then
    echo -e "  ${GREEN}✓${NC} PostgreSQL Primary (5432)"
else
    echo -e "  ${RED}✗${NC} PostgreSQL Primary (5432)"
fi

if pg_isready -h localhost -p 5433 > /dev/null 2>&1; then
    echo -e "  ${GREEN}✓${NC} PostgreSQL Replica 1 (5433)"
else
    echo -e "  ${RED}✗${NC} PostgreSQL Replica 1 (5433)"
fi

if pg_isready -h localhost -p 5434 > /dev/null 2>&1; then
    echo -e "  ${GREEN}✓${NC} PostgreSQL Replica 2 (5434)"
else
    echo -e "  ${RED}✗${NC} PostgreSQL Replica 2 (5434)"
fi

# Resource Usage
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}💾 Resource Usage${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""

docker stats --no-stream --format "table {{.Name}}\t{{.CPUPerc}}\t{{.MemUsage}}" \
  $(docker ps --filter "name=mazhai-" --format "{{.Names}}" | tr '\n' ' ') 2>/dev/null || \
  echo -e "${YELLOW}No running containers${NC}"

# Network Status
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}📡 Network Status${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""

if docker network inspect mazhai-cluster > /dev/null 2>&1; then
    CONNECTED_CONTAINERS=$(docker network inspect mazhai-cluster --format '{{range .Containers}}{{.Name}} {{end}}' | wc -w)
    echo -e "  Network: ${GREEN}mazhai-cluster${NC}"
    echo -e "  Connected containers: ${YELLOW}$CONNECTED_CONTAINERS${NC}"
else
    echo -e "  ${RED}✗${NC} Network 'mazhai-cluster' not found"
fi

# Volume Status
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}💿 Volume Status${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""

docker volume ls --filter "name=mazhai-" --format "table {{.Name}}\t{{.Driver}}\t{{.Mountpoint}}" 2>/dev/null || \
  echo -e "${YELLOW}No volumes found${NC}"

# Summary
echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${YELLOW}📋 Quick Summary${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""

TOTAL_CONTAINERS=$(docker ps --filter "name=mazhai-" --format "{{.Names}}" | wc -l)
TOTAL_VOLUMES=$(docker volume ls --filter "name=mazhai-" --format "{{.Name}}" | wc -l)

echo -e "  Running containers: ${GREEN}$TOTAL_CONTAINERS${NC}"
echo -e "  Data volumes:       ${YELLOW}$TOTAL_VOLUMES${NC}"

echo ""
echo -e "${YELLOW}Management Commands:${NC}"
echo "  Start cluster:  ./scripts/start-cluster.sh"
echo "  Stop cluster:   ./scripts/stop-cluster.sh"
echo "  View logs:      docker logs -f mazhai-meaf-node1"
echo "  Restart node:   docker-compose -f docker/node1/docker-compose.yml restart"
echo ""
