# Mazhai 3-Node Docker Cluster

This directory contains the Docker Compose configurations for deploying Mazhai across a 3-node cluster.

## Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                         NODE 1 (Primary)                         │
├─────────────────────────────────────────────────────────────────┤
│  • PostgreSQL Primary (5432)                                    │
│  • MEAF Service (8080)                                          │
│  • Nginx Ingress Gateway (7000, 443)                            │
│  • Redis Cache (6379)                                           │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                        NODE 2 (Replica)                          │
├─────────────────────────────────────────────────────────────────┤
│  • PostgreSQL Replica (5433)                                    │
│  • MEAF Service (8081)                                          │
│  • Identity & Provider Multiplexing (8082)                      │
│  • Audit & Compliance Service (8083)                            │
└─────────────────────────────────────────────────────────────────┘

┌─────────────────────────────────────────────────────────────────┐
│                        NODE 3 (Replica)                          │
├─────────────────────────────────────────────────────────────────┤
│  • PostgreSQL Replica (5434)                                    │
│  • MEAF Service (8084)                                          │
│  • WebRTC Signaling Service (8085)                              │
│  • Master Sync Hub (8086)                                       │
└─────────────────────────────────────────────────────────────────┘
```

## Quick Start

### Start All Nodes

```bash
# Start entire cluster (Node 1 → Node 2 → Node 3)
./scripts/start-cluster.sh all

# Start individual nodes
./scripts/start-cluster.sh node1
./scripts/start-cluster.sh node2
./scripts/start-cluster.sh node3
```

### Stop All Nodes

```bash
# Stop entire cluster (Node 3 → Node 2 → Node 1)
./scripts/stop-cluster.sh all

# Stop with data cleanup
./scripts/stop-cluster.sh all cleanup

# Stop individual nodes
./scripts/stop-cluster.sh node1
./scripts/stop-cluster.sh node2 cleanup
```

### Check Status

```bash
# View cluster status
./scripts/cluster-status.sh

# View logs for specific node
docker-compose -f docker/node1/docker-compose.yml logs -f

# View logs for specific service
docker logs -f mazhai-meaf-node1
```

## Node Details

### Node 1 (Primary)

**Services:**
- PostgreSQL Primary (5432)
- MEAF Service (8080)
- Nginx Ingress (7000, 443)
- Redis (6379)

**Directory:** `docker/node1/`

**Start:** `./scripts/start-cluster.sh node1`

**Access:**
- Ingress: http://localhost:7000
- MEAF API: http://localhost:8080/api/actuator/health
- Database: postgresql://postgres@localhost:5432/mazhai

### Node 2 (Replica)

**Services:**
- PostgreSQL Replica (5433)
- MEAF Service (8081)
- Identity Service (8082)
- Audit Service (8083)

**Directory:** `docker/node2/`

**Start:** `./scripts/start-cluster.sh node2`

**Access:**
- MEAF API: http://localhost:8081/api/actuator/health
- Database: postgresql://postgres@localhost:5433/mazhai

### Node 3 (Replica)

**Services:**
- PostgreSQL Replica (5434)
- MEAF Service (8084)
- WebRTC Signaling (8085)
- Sync Hub (8086)

**Directory:** `docker/node3/`

**Start:** `./scripts/start-cluster.sh node3`

**Access:**
- MEAF API: http://localhost:8084/api/actuator/health
- Database: postgresql://postgres@localhost:5434/mazhai

## Environment Variables

Create `.env` files in each node directory:

```bash
# docker/node1/.env
DB_PASSWORD=your-secure-password
JWT_SECRET=3cf3bd9f2da514c2227cb28db9b723cb5ab61dae1d6a929897701ad1aea54bb3

# docker/node2/.env
DB_PASSWORD=your-secure-password
JWT_SECRET=3cf3bd9f2da514c2227cb28db9b723cb5ab61dae1d6a929897701ad1aea54bb3

# docker/node3/.env
DB_PASSWORD=your-secure-password
JWT_SECRET=3cf3bd9f2da514c2227cb28db9b723cb5ab61dae1d6a929897701ad1aea54bb3
```

## Load Balancing

The Nginx ingress on Node 1 automatically load balances requests across all MEAF service instances:

```
Request → Nginx (7000)
    ↓
  Round-robin to:
    • Node 1 MEAF (8080) - Primary
    • Node 2 MEAF (8081) - Backup
    • Node 3 MEAF (8084) - Backup
```

## Data Persistence

Data is persisted in Docker volumes:

```bash
# View volumes
docker volume ls | grep mazhai

# Volumes:
# - mazhai-postgres-node1-data
# - mazhai-postgres-node2-data
# - mazhai-postgres-node3-data
# - mazhai-redis-node1-data
```

## Troubleshooting

### Container won't start

```bash
# Check logs
docker-compose -f docker/node1/docker-compose.yml logs

# Rebuild
docker-compose -f docker/node1/docker-compose.yml up -d --build
```

### Database connection issues

```bash
# Check PostgreSQL is running
docker ps | grep postgres

# Test connection
docker exec -it mazhai-postgres-node1 psql -U postgres -d mazhai -c "SELECT 1;"
```

### Network issues

```bash
# Recreate network
docker network rm mazhai-cluster
docker network create mazhai-cluster

# Restart nodes
./scripts/stop-cluster.sh all
./scripts/start-cluster.sh all
```

### Port conflicts

If ports are already in use, modify the port mappings in the respective `docker-compose.yml` files.

## Production Deployment

For production deployment across 3 physical laptops:

1. **Laptop 1:** Run Node 1 services
2. **Laptop 2:** Run Node 2 services
3. **Laptop 3:** Run Node 3 services

Update `nginx.conf` to use actual IP addresses instead of `localhost`:

```nginx
upstream meaf_backend {
    server 192.168.1.10:8080;  # Laptop 1
    server 192.168.1.11:8081;  # Laptop 2
    server 192.168.1.12:8084;  # Laptop 3
}
```

## Monitoring

```bash
# Resource usage
docker stats

# Container status
./scripts/cluster-status.sh

# Service health
curl http://localhost:7000/health
curl http://localhost:8080/api/actuator/health
```

## Backup & Restore

```bash
# Backup PostgreSQL
docker exec mazhai-postgres-node1 pg_dump -U postgres mazhai > backup.sql

# Restore
cat backup.sql | docker exec -i mazhai-postgres-node1 psql -U postgres mazhai
```

## Useful Commands

```bash
# Start cluster
./scripts/start-cluster.sh all

# Stop cluster (keep data)
./scripts/stop-cluster.sh all

# Stop cluster (remove data)
./scripts/stop-cluster.sh all cleanup

# Check status
./scripts/cluster-status.sh

# View logs
docker-compose -f docker/node1/docker-compose.yml logs -f meaf-service

# Restart specific service
docker-compose -f docker/node1/docker-compose.yml restart meaf-service

# Execute command in container
docker exec -it mazhai-meaf-node1 /bin/sh

# View network
docker network inspect mazhai-cluster
```
