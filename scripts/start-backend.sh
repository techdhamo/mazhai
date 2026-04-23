#!/bin/bash
# MEAF v2: Start Spring Boot Backend

set -e

echo "🚀 Starting MEAF Backend..."

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
BACKEND_DIR="$PROJECT_ROOT/backend"

cd "$BACKEND_DIR"

# Check if Maven is installed
if ! command -v mvn &> /dev/null; then
    echo "❌ Maven not found. Please install Maven."
    exit 1
fi

# Check if PostgreSQL is running
if ! pg_isready -h localhost -p 5432 &> /dev/null; then
    echo "❌ PostgreSQL is not running. Start it with:"
    echo "   brew services start postgresql@14"
    exit 1
fi

echo "✓ PostgreSQL is running"

# Build if needed
if [ ! -f "target/meaf-backend-2.0.0.jar" ]; then
    echo "📦 Building backend..."
    mvn clean package -DskipTests
fi

echo "🔧 Starting Spring Boot with local profile..."
mvn spring-boot:run -Dspring-boot.run.profiles=local

# Alternative: Run JAR directly
# java -jar target/meaf-backend-2.0.0.jar --spring.profiles.active=local
