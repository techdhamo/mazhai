#!/bin/bash
# MEAF v2: Complete Health Check

echo "🏥 MEAF v2: Health Check"
echo "========================"

# Colors
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m'

check_service() {
    local name=$1
    local url=$2
    
    if curl -s -f "$url" > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} $name: UP"
        return 0
    else
        echo -e "${RED}✗${NC} $name: DOWN"
        return 1
    fi
}

check_postgres() {
    if pg_isready -h localhost -p 5432 > /dev/null 2>&1; then
        echo -e "${GREEN}✓${NC} PostgreSQL: UP"
        
        # Check table count
        TABLE_COUNT=$(psql -U postgres -d mazhai -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';" 2>/dev/null)
        if [ ! -z "$TABLE_COUNT" ]; then
            echo "  Tables: $TABLE_COUNT"
        fi
        return 0
    else
        echo -e "${RED}✗${NC} PostgreSQL: DOWN"
        return 1
    fi
}

# Check all services
echo ""
echo "Infrastructure:"
check_postgres
echo ""

echo "Backend Services:"
check_service "Spring Boot (8080)" "http://localhost:8080/api/actuator/health"
echo ""

echo "Frontend:"
check_service "Next.js (3001)" "http://localhost:3001"
echo ""

# Test MEAF flow
echo "MEAF Integration Test:"
echo -e "${YELLOW}Testing SEM generation...${NC}"

# Login and get session
SESSION=$(curl -s -X POST http://localhost:3001/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"test@mazhai.dev","password":"test123"}' \
  -c /tmp/meaf-cookies.txt 2>/dev/null)

if echo "$SESSION" | grep -q "success.*true"; then
    echo -e "${GREEN}✓${NC} Authentication: SUCCESS"
    
    # Generate SEM
    SEM=$(curl -s -X POST http://localhost:3001/api/meaf/generate-sem-v2 \
      -b /tmp/meaf-cookies.txt 2>/dev/null)
    
    if echo "$SEM" | grep -q "success.*true"; then
        GRANTS=$(echo "$SEM" | grep -o '"grantsCount":[0-9]*' | grep -o '[0-9]*')
        echo -e "${GREEN}✓${NC} SEM Generation: SUCCESS ($GRANTS grants)"
    else
        echo -e "${RED}✗${NC} SEM Generation: FAILED"
    fi
else
    echo -e "${RED}✗${NC} Authentication: FAILED"
fi

# Cleanup
rm -f /tmp/meaf-cookies.txt

echo ""
echo "========================"
echo "Health check complete!"
