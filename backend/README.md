# MEAF Backend - Spring Boot

Mazhai Entitlement & Authorization Framework - Spring Boot Backend Implementation

## Overview

This is the Spring Boot backend for MEAF v2, providing:
- 8-level hierarchical entitlement management
- Recursive CTE-based SEM generation
- JWT-signed entitlement manifests
- Complete audit logging
- RESTful API for Next.js frontend

## Architecture

```
PostgreSQL (8-Level Hierarchy)
    ↓
JPA Entities (Domain → Product → ... → Attribute)
    ↓
Recursive CTE Stored Procedures
    ↓
SEM Service (JWT Signing)
    ↓
REST API Controllers
    ↓
Next.js Frontend
```

## Prerequisites

- Java 21
- Maven 3.8+
- PostgreSQL 14+
- Database schema initialized (see `/web/lib/meaf/schema-v2.sql`)

## Setup

### 1. Database Setup

```bash
# Create database
createdb mazhai

# Run schema
psql -U postgres -d mazhai -f ../web/lib/meaf/schema-v2.sql

# Seed data
psql -U postgres -d mazhai -f ../web/lib/meaf/seed-data-v2.sql

# Create stored procedures
psql -U postgres -d mazhai -f ../web/lib/meaf/recursive-cte.sql
```

### 2. Configuration

Create `src/main/resources/application-local.yml`:

```yaml
spring:
  datasource:
    url: jdbc:postgresql://localhost:5432/mazhai
    username: postgres
    password: your-password

meaf:
  jwt:
    secret: 3cf3bd9f2da514c2227cb28db9b723cb5ab61dae1d6a929897701ad1aea54bb3
```

### 3. Build & Run

```bash
# Build
mvn clean package

# Run
mvn spring-boot:run

# Or run with profile
mvn spring-boot:run -Dspring-boot.run.profiles=local
```

Server starts on: `http://localhost:8080`

## API Endpoints

### Generate SEM
```bash
POST /api/meaf/generate-sem
Authorization: Bearer <token>

Response:
{
  "success": true,
  "sem": "eyJhbGciOiJIUzI1NiJ9...",
  "version": "2.0.0",
  "expiresIn": 604800000,
  "grantsCount": 47
}
```

### Check Access
```bash
POST /api/meaf/check-access
Authorization: Bearer <token>
Content-Type: application/json

{
  "path": "tools.hash-generator.sha256.file-hashing"
}

Response:
{
  "allowed": true,
  "path": "tools.hash-generator.sha256.file-hashing"
}
```

### Get Attribute
```bash
POST /api/meaf/get-attribute
Authorization: Bearer <token>
Content-Type: application/json

{
  "attributePath": "tools.hash-generator.sha256.main-workspace.input-panel.file-hashing.sha256_file_hash_execute.max_file_upload_bytes"
}

Response:
{
  "attributePath": "...",
  "value": {
    "value": 10737418240,
    "unit": "bytes",
    "display": "10GB"
  }
}
```

## Project Structure

```
backend/
├── src/main/java/com/mazhai/meaf/
│   ├── MeafBackendApplication.java
│   ├── entity/
│   │   ├── DomainMaster.java
│   │   ├── ProductMaster.java
│   │   ├── SubproductMaster.java
│   │   ├── ScreenMaster.java
│   │   ├── LayoutMaster.java
│   │   ├── FeatureMaster.java
│   │   ├── FunctionMaster.java
│   │   ├── AttributeMaster.java
│   │   ├── UserMaster.java
│   │   ├── TierMaster.java
│   │   ├── TierEntitlementConfig.java
│   │   └── AuditMaster.java
│   ├── repository/
│   │   ├── EntitlementRepository.java
│   │   ├── UserRepository.java
│   │   └── AuditRepository.java
│   ├── service/
│   │   ├── SEMService.java
│   │   └── AuditService.java
│   ├── controller/
│   │   └── EntitlementController.java
│   ├── dto/
│   │   ├── SEMResponse.java
│   │   └── EntitlementRow.java
│   └── config/
│       └── CorsConfig.java
├── src/main/resources/
│   └── application.yml
└── pom.xml
```

## Key Features

### 8-Level Entity Hierarchy
- JPA entities with cascading relationships
- Lazy loading for performance
- Automatic timestamps

### Recursive CTE Integration
- Native query execution
- Flattened permission tree
- O(1) client lookups

### JWT Signing
- JJWT library
- HS256 algorithm
- 7-day expiration

### Audit Logging
- Async processing
- Complete action trail
- IP and User-Agent tracking

### Caching
- Caffeine cache
- 7-day TTL
- User-based keys

## Development

### Run Tests
```bash
mvn test
```

### Generate Coverage Report
```bash
mvn jacoco:report
```

### Format Code
```bash
mvn spotless:apply
```

## Production Deployment

### Build JAR
```bash
mvn clean package -DskipTests
```

### Run JAR
```bash
java -jar target/meaf-backend-2.0.0.jar \
  --spring.profiles.active=prod \
  --spring.datasource.password=${DB_PASSWORD} \
  --meaf.jwt.secret=${JWT_SECRET}
```

### Docker
```bash
# Build image
docker build -t meaf-backend:2.0.0 .

# Run container
docker run -p 8080:8080 \
  -e SPRING_PROFILES_ACTIVE=prod \
  -e DB_PASSWORD=secret \
  -e JWT_SECRET=your-secret \
  meaf-backend:2.0.0
```

## Monitoring

### Health Check
```bash
curl http://localhost:8080/api/actuator/health
```

### Metrics
```bash
curl http://localhost:8080/api/actuator/metrics
```

## Troubleshooting

### Database Connection Issues
```bash
# Test connection
psql -U postgres -d mazhai -c "SELECT COUNT(*) FROM domain_master;"
```

### Slow SEM Generation
```sql
-- Check query performance
EXPLAIN ANALYZE SELECT * FROM generate_user_sem('user-uuid'::UUID, 3);
```

### Cache Issues
```bash
# Clear cache
curl -X POST http://localhost:8080/api/actuator/caches/sem-cache
```

## License

Proprietary - Mazhai Platform
