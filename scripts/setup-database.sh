#!/bin/bash
# MEAF v2: Database Setup Script
# Sets up PostgreSQL with complete MEAF schema

set -e

echo "🗄️  MEAF v2: Database Setup"
echo "=============================="

# Configuration
DB_NAME="mazhai"
DB_USER="postgres"
SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m' # No Color

echo -e "${YELLOW}Step 1: Checking PostgreSQL...${NC}"
if ! command -v psql &> /dev/null; then
    echo -e "${RED}❌ PostgreSQL not found. Please install:${NC}"
    echo "   brew install postgresql@14"
    exit 1
fi
echo -e "${GREEN}✓ PostgreSQL found${NC}"

echo -e "${YELLOW}Step 2: Creating database...${NC}"
if psql -U $DB_USER -lqt | cut -d \| -f 1 | grep -qw $DB_NAME; then
    echo -e "${YELLOW}⚠️  Database '$DB_NAME' already exists${NC}"
    read -p "Drop and recreate? (y/N): " -n 1 -r
    echo
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        dropdb -U $DB_USER $DB_NAME
        createdb -U $DB_USER $DB_NAME
        echo -e "${GREEN}✓ Database recreated${NC}"
    fi
else
    createdb -U $DB_USER $DB_NAME
    echo -e "${GREEN}✓ Database created${NC}"
fi

echo -e "${YELLOW}Step 3: Running schema (8-level hierarchy)...${NC}"
psql -U $DB_USER -d $DB_NAME -f "$PROJECT_ROOT/web/lib/meaf/schema-v2.sql"
echo -e "${GREEN}✓ Schema created${NC}"

echo -e "${YELLOW}Step 4: Seeding master tables...${NC}"
psql -U $DB_USER -d $DB_NAME -f "$PROJECT_ROOT/web/lib/meaf/seed-data-v2.sql"
echo -e "${GREEN}✓ Seed data inserted${NC}"

echo -e "${YELLOW}Step 5: Creating recursive CTE functions...${NC}"
psql -U $DB_USER -d $DB_NAME -f "$PROJECT_ROOT/web/lib/meaf/recursive-cte.sql"
echo -e "${GREEN}✓ Functions created${NC}"

echo -e "${YELLOW}Step 6: Creating test user...${NC}"
psql -U $DB_USER -d $DB_NAME <<EOF
INSERT INTO user_master (user_id, email, current_tier_id)
VALUES (
  '550e8400-e29b-41d4-a716-446655440000'::UUID,
  'test@mazhai.dev',
  3
)
ON CONFLICT (email) DO NOTHING;
EOF
echo -e "${GREEN}✓ Test user created (test@mazhai.dev, PRO tier)${NC}"

echo -e "${YELLOW}Step 7: Verifying setup...${NC}"
TABLE_COUNT=$(psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM information_schema.tables WHERE table_schema = 'public';")
TIER_COUNT=$(psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM tier_master;")
DOMAIN_COUNT=$(psql -U $DB_USER -d $DB_NAME -t -c "SELECT COUNT(*) FROM domain_master;")

echo "   Tables: $TABLE_COUNT"
echo "   Tiers: $TIER_COUNT"
echo "   Domains: $DOMAIN_COUNT"

echo -e "${YELLOW}Step 8: Testing recursive CTE...${NC}"
psql -U $DB_USER -d $DB_NAME -c "SELECT COUNT(*) as grant_count FROM generate_user_sem('550e8400-e29b-41d4-a716-446655440000'::UUID, 3);"

echo ""
echo -e "${GREEN}✅ Database setup complete!${NC}"
echo ""
echo "Connection details:"
echo "  Database: $DB_NAME"
echo "  User: $DB_USER"
echo "  URL: postgresql://$DB_USER@localhost:5432/$DB_NAME"
echo ""
echo "Test user:"
echo "  Email: test@mazhai.dev"
echo "  Password: test123"
echo "  Tier: PRO"
echo "  User ID: 550e8400-e29b-41d4-a716-446655440000"
