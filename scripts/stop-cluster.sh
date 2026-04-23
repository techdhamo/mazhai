#!/bin/bash
# Mazhai Cluster: Stop All Nodes (Node-by-Node)
# Usage: ./scripts/stop-cluster.sh [node1|node2|node3|all]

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
║   🛑 MAZHAI CLUSTER - Graceful Shutdown                  ║
║   Stopping nodes in reverse order...                     ║
║                                                           ║
╚═══════════════════════════════════════════════════════════╝
EOF
echo -e "${NC}"

# Function to stop a node
stop_node() {
    local node=$1
    local node_dir="$DOCKER_DIR/$node"
    
    echo ""
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
    echo -e "${YELLOW}🛑 Stopping $node...${NC}"
    echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
    
    if [ ! -d "$node_dir" ]; then
        echo -e "${RED}❌ Directory not found: $node_dir${NC}"
        return 1
    fi
    
    cd "$node_dir"
    
    # Check if services are running
    if ! docker-compose ps | grep -q "Up"; then
        echo -e "${YELLOW}⚠️  No running services found for $node${NC}"
        cd "$PROJECT_ROOT"
        return 0
    fi
    
    # Graceful shutdown
    echo -e "${YELLOW}📊 Current services:${NC}"
    docker-compose ps
    
    echo ""
    echo -e "${YELLOW}🔄 Stopping services gracefully...${NC}"
    docker-compose stop
    
    echo -e "${YELLOW}🗑️  Removing containers...${NC}"
    docker-compose down
    
    echo -e "${GREEN}✅ $node stopped successfully!${NC}"
    
    cd "$PROJECT_ROOT"
}

# Function to stop with data removal
stop_node_with_cleanup() {
    local node=$1
    local node_dir="$DOCKER_DIR/$node"
    
    cd "$node_dir"
    
    echo -e "${YELLOW}🗑️  Removing containers and volumes...${NC}"
    docker-compose down -v
    
    echo -e "${GREEN}✅ $node stopped and cleaned!${NC}"
    
    cd "$PROJECT_ROOT"
}

# Parse arguments
NODE_TO_STOP=${1:-all}
CLEANUP=${2:-false}

case $NODE_TO_STOP in
    node1)
        if [ "$CLEANUP" = "cleanup" ]; then
            stop_node_with_cleanup "node1"
        else
            stop_node "node1"
        fi
        ;;
    node2)
        if [ "$CLEANUP" = "cleanup" ]; then
            stop_node_with_cleanup "node2"
        else
            stop_node "node2"
        fi
        ;;
    node3)
        if [ "$CLEANUP" = "cleanup" ]; then
            stop_node_with_cleanup "node3"
        else
            stop_node "node3"
        fi
        ;;
    all)
        echo -e "${YELLOW}🎯 Stopping all nodes in reverse order...${NC}"
        echo -e "${YELLOW}   (Node 3 → Node 2 → Node 1)${NC}"
        echo ""
        
        # Node 3 (Replica) - Stop first
        echo -e "${BLUE}Step 1/3: Stopping Node 3 (Replica)${NC}"
        if [ "$CLEANUP" = "cleanup" ]; then
            stop_node_with_cleanup "node3"
        else
            stop_node "node3"
        fi
        
        echo ""
        echo -e "${YELLOW}⏳ Waiting 3 seconds...${NC}"
        sleep 3
        
        # Node 2 (Replica)
        echo ""
        echo -e "${BLUE}Step 2/3: Stopping Node 2 (Replica)${NC}"
        if [ "$CLEANUP" = "cleanup" ]; then
            stop_node_with_cleanup "node2"
        else
            stop_node "node2"
        fi
        
        echo ""
        echo -e "${YELLOW}⏳ Waiting 3 seconds...${NC}"
        sleep 3
        
        # Node 1 (Primary) - Stop last
        echo ""
        echo -e "${BLUE}Step 3/3: Stopping Node 1 (Primary)${NC}"
        if [ "$CLEANUP" = "cleanup" ]; then
            stop_node_with_cleanup "node1"
        else
            stop_node "node1"
        fi
        
        # Remove network if cleanup requested
        if [ "$CLEANUP" = "cleanup" ]; then
            echo ""
            echo -e "${YELLOW}🗑️  Removing cluster network...${NC}"
            docker network rm mazhai-cluster 2>/dev/null || echo -e "${YELLOW}⚠️  Network already removed${NC}"
        fi
        
        echo ""
        echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
        echo -e "${GREEN}🎉 All nodes stopped successfully!${NC}"
        echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
        ;;
    *)
        echo -e "${RED}❌ Invalid node: $NODE_TO_STOP${NC}"
        echo "Usage: $0 [node1|node2|node3|all] [cleanup]"
        echo ""
        echo "Examples:"
        echo "  $0 all              # Stop all nodes (keep data)"
        echo "  $0 all cleanup      # Stop all nodes and remove volumes"
        echo "  $0 node1            # Stop only node1"
        echo "  $0 node2 cleanup    # Stop node2 and remove its volumes"
        exit 1
        ;;
esac

# Verify shutdown
echo ""
echo -e "${YELLOW}🔍 Verifying shutdown...${NC}"
RUNNING_CONTAINERS=$(docker ps --filter "name=mazhai-" --format "{{.Names}}" | wc -l)

if [ "$RUNNING_CONTAINERS" -eq 0 ]; then
    echo -e "${GREEN}✅ All Mazhai containers stopped${NC}"
else
    echo -e "${YELLOW}⚠️  Still running containers:${NC}"
    docker ps --filter "name=mazhai-" --format "table {{.Names}}\t{{.Status}}"
fi

echo ""
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo -e "${GREEN}✅ Shutdown Complete${NC}"
echo -e "${BLUE}═══════════════════════════════════════════════════════${NC}"
echo ""

if [ "$CLEANUP" != "cleanup" ]; then
    echo -e "${YELLOW}💡 Tip: Data volumes are preserved.${NC}"
    echo -e "${YELLOW}   To remove all data, run: $0 $NODE_TO_STOP cleanup${NC}"
    echo ""
fi

echo -e "${YELLOW}Management Commands:${NC}"
echo "  Start cluster: ./scripts/start-cluster.sh"
echo "  Check status:  ./scripts/cluster-status.sh"
echo "  View volumes:  docker volume ls | grep mazhai"
echo ""
