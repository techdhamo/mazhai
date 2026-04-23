# Mazhai API - Spring Boot Backend

## Overview

This is the **lightweight control plane** for the Mazhai ecosystem. It handles authentication, payment webhooks, and CRDT synchronization while offloading 99% of computation to client devices.

## Architecture

### Responsibilities

1. **Authentication**: JWS token issuance, OAuth integration
2. **Payment Processing**: Razorpay/Stripe webhooks
3. **AI Quota Management**: Track and enforce daily limits
4. **CRDT Sync**: Conflict resolution for offline-first data

### Technology Stack

- **Java 21** with Virtual Threads
- **Spring Boot 3.2.5**
- **PostgreSQL** for persistent data
- **Redis** for rate limiting
- **JWT** for stateless authentication

## Prerequisites

- Java 21 or higher
- Maven 3.8+
- PostgreSQL 15+
- Redis 7+

## Setup

### 1. Database Setup

```bash
# Create PostgreSQL database
createdb mazhai

# Or using psql
psql -U postgres
CREATE DATABASE mazhai;
```

### 2. Redis Setup

```bash
# Install Redis (macOS)
brew install redis

# Start Redis
redis-server
```

### 3. Environment Variables

Create `.env` file or set environment variables:

```bash
export DB_USERNAME=postgres
export DB_PASSWORD=your_password
export REDIS_HOST=localhost
export REDIS_PORT=6379
export JWT_SECRET=your-256-bit-secret-key-change-in-production
export GOOGLE_CLIENT_ID=your_google_client_id
export GOOGLE_CLIENT_SECRET=your_google_client_secret
export GITHUB_CLIENT_ID=your_github_client_id
export GITHUB_CLIENT_SECRET=your_github_client_secret
export CORS_ORIGINS=http://localhost:3000,https://mazhai.org
```

### 4. Build and Run

```bash
# Build the project
./mvnw clean package

# Run the application
./mvnw spring-boot:run

# Or run the JAR
java -jar target/mazhai-api-1.0.0.jar
```

The API will be available at `http://localhost:8080/api`

## API Endpoints

### Authentication

```
POST /api/auth/register
POST /api/auth/login
POST /api/auth/exchange
GET  /api/auth/me
POST /api/auth/logout
```

### Example: Register

```bash
curl -X POST http://localhost:8080/api/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "user@example.com",
    "name": "John Doe"
  }'
```

Response:
```json
{
  "token": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
  "user": {
    "id": "123e4567-e89b-12d3-a456-426614174000",
    "email": "user@example.com",
    "name": "John Doe",
    "tier": "FREE",
    "aiQueriesRemaining": 5
  }
}
```

## Database Schema

### Users Table
```sql
CREATE TABLE users (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  email VARCHAR(255) UNIQUE,
  phone VARCHAR(20) UNIQUE,
  name VARCHAR(255) NOT NULL,
  tier VARCHAR(20) NOT NULL DEFAULT 'FREE',
  firebase_uid VARCHAR(255),
  google_id VARCHAR(255),
  github_id VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT NOW(),
  updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
```

### Subscriptions Table
```sql
CREATE TABLE subscriptions (
  id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
  user_id UUID NOT NULL REFERENCES users(id),
  tier VARCHAR(20) NOT NULL,
  status VARCHAR(20) NOT NULL,
  started_at TIMESTAMP,
  expires_at TIMESTAMP,
  razorpay_subscription_id VARCHAR(255),
  stripe_subscription_id VARCHAR(255),
  created_at TIMESTAMP NOT NULL DEFAULT NOW()
);
```

### AI Quotas Table
```sql
CREATE TABLE ai_quotas (
  user_id UUID PRIMARY KEY REFERENCES users(id),
  queries_remaining INT NOT NULL DEFAULT 5,
  reset_at TIMESTAMP NOT NULL,
  updated_at TIMESTAMP NOT NULL DEFAULT NOW()
);
```

## Configuration

### Application Properties

See `src/main/resources/application.yml` for full configuration.

Key settings:
- **JWT Expiration**: 24 hours (86400000 ms)
- **Free Tier AI Quota**: 5 queries/day
- **Rate Limits**: 100 req/hour (Guest), 1000 req/hour (Free), 10000 req/hour (Pro)

## Security

### JWT Authentication

- Tokens are signed using HS256 algorithm
- Stored in HttpOnly cookies on the frontend
- 24-hour expiration with automatic refresh

### CORS

Configured to allow requests from:
- `http://localhost:3000` (development)
- `https://mazhai.org` (production)

### Rate Limiting

Redis-based sliding window rate limiting:
- **Guest**: 100 requests/hour
- **Free**: 1000 requests/hour
- **Pro**: 10000 requests/hour

## Monitoring

### Health Check

```bash
curl http://localhost:8080/api/actuator/health
```

### Metrics

```bash
curl http://localhost:8080/api/actuator/metrics
```

### Prometheus Endpoint

```bash
curl http://localhost:8080/api/actuator/prometheus
```

## Testing

```bash
# Run all tests
./mvnw test

# Run with coverage
./mvnw test jacoco:report
```

## Deployment

### Docker

```bash
# Build image
docker build -t mazhai-api .

# Run container
docker run -p 8080:8080 \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=password \
  -e REDIS_HOST=redis \
  mazhai-api
```

### Production Checklist

- [ ] Change JWT_SECRET to a strong random value
- [ ] Configure production database credentials
- [ ] Set up SSL/TLS certificates
- [ ] Configure Cloudflare Tunnel
- [ ] Enable production logging
- [ ] Set up monitoring and alerts
- [ ] Configure backup strategy
- [ ] Review CORS origins
- [ ] Enable rate limiting
- [ ] Set up CI/CD pipeline

## Architecture Decisions

### Why Java 21 Virtual Threads?

Virtual threads allow handling millions of concurrent connections with minimal memory overhead. Perfect for I/O-bound operations like database queries and API calls.

### Why Stateless JWT?

- No server-side session storage required
- Horizontal scaling without sticky sessions
- Works seamlessly with Cloudflare Tunnel

### Why PostgreSQL?

- ACID compliance for financial transactions
- JSON support for flexible data
- Excellent performance for read-heavy workloads

### Why Redis?

- Ultra-fast rate limiting
- Session caching
- Real-time quota tracking

## Troubleshooting

### Database Connection Issues

```bash
# Check PostgreSQL is running
pg_isready

# Test connection
psql -U postgres -d mazhai -c "SELECT 1;"
```

### Redis Connection Issues

```bash
# Check Redis is running
redis-cli ping

# Should return: PONG
```

### Port Already in Use

```bash
# Find process using port 8080
lsof -i :8080

# Kill the process
kill -9 <PID>
```

## License

Proprietary - All rights reserved
