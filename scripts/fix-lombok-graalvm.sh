#!/bin/bash
# Fix Lombok compilation issues with GraalVM
# This script switches to Java 21 and rebuilds the project

set -e

GREEN='\033[0;32m'
YELLOW='\033[1;33m'
RED='\033[0;31m'
NC='\033[0m'

echo -e "${YELLOW}🔧 Fixing Lombok + GraalVM Compilation Issues${NC}"
echo ""

# Check if SDKMAN is installed
if [ ! -d "$HOME/.sdkman" ]; then
    echo -e "${RED}❌ SDKMAN not found. Installing...${NC}"
    curl -s "https://get.sdkman.io" | bash
    source "$HOME/.sdkman/bin/sdkman-init.sh"
fi

# Source SDKMAN
source "$HOME/.sdkman/bin/sdkman-init.sh"

# Check current Java version
echo -e "${YELLOW}Current Java version:${NC}"
java -version

# Install Java 21 GraalVM if not present
echo ""
echo -e "${YELLOW}📥 Installing Java 21 GraalVM CE...${NC}"
sdk install java 21.0.2-graalce || true

# Switch to Java 21
echo -e "${YELLOW}🔄 Switching to Java 21 GraalVM...${NC}"
sdk use java 21.0.2-graalce

# Verify
echo ""
echo -e "${GREEN}✅ New Java version:${NC}"
java -version

# Clean and rebuild
echo ""
echo -e "${YELLOW}🏗️  Cleaning and rebuilding project...${NC}"
cd "$(dirname "$0")/../backend"

mvn clean compile -DskipTests

if [ $? -eq 0 ]; then
    echo ""
    echo -e "${GREEN}✅ Build successful!${NC}"
    echo ""
    echo -e "${YELLOW}🚀 Starting backend on port 10200...${NC}"
    mvn spring-boot:run
else
    echo ""
    echo -e "${RED}❌ Build failed. Check errors above.${NC}"
    exit 1
fi
