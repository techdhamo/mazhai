#!/bin/bash
# MEAF v2: Docker Deployment Script

set -e

echo "🐳 MEAF v2: Docker Deployment"
echo "=============================="

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
PROJECT_ROOT="$(dirname "$SCRIPT_DIR")"

cd "$PROJECT_ROOT"

# Check if docker-compose exists
if [ ! -f "docker-compose.yml" ]; then
    echo "Creating docker-compose.yml..."
    cat > docker-compose.yml <<'EOF'
version: '3.8'

services:
  postgres:
    image: postgres:14-alpine
    container_name: mazhai-postgres
    environment:
      POSTGRES_DB: mazhai
      POSTGRES_USER: postgres
      POSTGRES_PASSWORD: postgres
    ports:
      - "5432:5432"
    volumes:
      - postgres-data:/var/lib/postgresql/data
      - ./web/lib/meaf/schema-v2.sql:/docker-entrypoint-initdb.d/1-schema.sql
      - ./web/lib/meaf/seed-data-v2.sql:/docker-entrypoint-initdb.d/2-seed.sql
      - ./web/lib/meaf/recursive-cte.sql:/docker-entrypoint-initdb.d/3-functions.sql
    healthcheck:
      test: ["CMD-SHELL", "pg_isready -U postgres"]
      interval: 10s
      timeout: 5s
      retries: 5

  backend:
    build:
      context: ./backend
      dockerfile: Dockerfile
    container_name: mazhai-backend
    ports:
      - "8080:8080"
    environment:
      SPRING_PROFILES_ACTIVE: prod
      SPRING_DATASOURCE_URL: jdbc:postgresql://postgres:5432/mazhai
      SPRING_DATASOURCE_USERNAME: postgres
      SPRING_DATASOURCE_PASSWORD: postgres
      MEAF_JWT_SECRET: 3cf3bd9f2da514c2227cb28db9b723cb5ab61dae1d6a929897701ad1aea54bb3
    depends_on:
      postgres:
        condition: service_healthy
    restart: unless-stopped

  frontend:
    build:
      context: ./web
      dockerfile: Dockerfile
    container_name: mazhai-frontend
    ports:
      - "3001:3000"
    environment:
      NEXT_PUBLIC_API_URL: http://backend:8080/api
      JWT_SECRET: 3cf3bd9f2da514c2227cb28db9b723cb5ab61dae1d6a929897701ad1aea54bb3
      NODE_ENV: production
    depends_on:
      - backend
    restart: unless-stopped

volumes:
  postgres-data:
EOF
fi

# Create Dockerfiles if they don't exist
if [ ! -f "backend/Dockerfile" ]; then
    echo "Creating backend/Dockerfile..."
    cat > backend/Dockerfile <<'EOF'
FROM eclipse-temurin:21-jdk-alpine AS build
WORKDIR /app
COPY pom.xml .
COPY src ./src
COPY mvnw .
COPY .mvn .mvn
RUN chmod +x mvnw
RUN ./mvnw clean package -DskipTests

FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=build /app/target/meaf-backend-2.0.0.jar app.jar
EXPOSE 8080
ENTRYPOINT ["java", "-jar", "app.jar"]
EOF
fi

if [ ! -f "web/Dockerfile" ]; then
    echo "Creating web/Dockerfile..."
    cat > web/Dockerfile <<'EOF'
FROM node:20-alpine AS build
WORKDIR /app
COPY package*.json ./
RUN npm ci
COPY . .
RUN npm run build

FROM node:20-alpine
WORKDIR /app
COPY --from=build /app/.next ./.next
COPY --from=build /app/public ./public
COPY --from=build /app/package*.json ./
COPY --from=build /app/node_modules ./node_modules
EXPOSE 3000
CMD ["npm", "start"]
EOF
fi

echo "🏗️  Building and starting services..."
docker-compose up -d --build

echo ""
echo "⏳ Waiting for services to be healthy..."
sleep 10

echo ""
echo "📊 Service Status:"
docker-compose ps

echo ""
echo "✅ Deployment complete!"
echo ""
echo "Access points:"
echo "  Frontend: http://localhost:3001"
echo "  Backend:  http://localhost:8080"
echo "  Database: postgresql://postgres:postgres@localhost:5432/mazhai"
echo ""
echo "Useful commands:"
echo "  docker-compose logs -f          # View logs"
echo "  docker-compose down             # Stop services"
echo "  docker-compose restart backend  # Restart backend"
