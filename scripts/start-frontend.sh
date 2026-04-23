#!/bin/bash
# MEAF v2: Start Next.js Frontend

set -e

echo "🌐 Starting Next.js Frontend..."

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"
WEB_DIR="$PROJECT_ROOT/web"

cd "$WEB_DIR"

# Check if node_modules exists
if [ ! -d "node_modules" ]; then
    echo "📦 Installing dependencies..."
    npm install
fi

# Check if .env.local exists
if [ ! -f ".env.local" ]; then
    echo "⚙️  Creating .env.local..."
    cat > .env.local <<EOF
# MEAF Configuration
JWT_SECRET=3cf3bd9f2da514c2227cb28db9b723cb5ab61dae1d6a929897701ad1aea54bb3
NEXT_PUBLIC_API_URL=http://localhost:8080/api
NEXT_PUBLIC_APP_URL=http://localhost:3001

# Database (for server-side operations)
DATABASE_URL=postgresql://postgres@localhost:5432/mazhai
EOF
    echo "✓ .env.local created"
fi

echo "🚀 Starting Next.js development server..."
npm run dev
