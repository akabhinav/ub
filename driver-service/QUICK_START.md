# Driver Service - Quick Start Guide

This guide will help you get the Driver Service up and running in minutes.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- Docker and Docker Compose (for dependencies)
- Git

## Quick Start Options

### Option 1: Docker Compose (Recommended for Development)

This is the fastest way to get started. Docker Compose will start all dependencies and the application.

```bash
# Navigate to driver-service directory
cd /home/user/ub/driver-service

# Start all services (PostgreSQL, Redis, Kafka, Driver Service)
docker-compose up -d

# Check logs
docker-compose logs -f driver-service

# Access the application
curl http://localhost:8083/api/drivers/health
```

**What's included:**
- PostgreSQL with PostGIS (port 5432)
- Redis (port 6379)
- Kafka + Zookeeper (port 9092)
- Eureka Server (port 8761)
- Driver Service (port 8083)
- pgAdmin (port 5050) - Database UI
- Redis Commander (port 8081) - Redis UI
- Kafka UI (port 8080) - Kafka UI

### Option 2: Local Development (Manual Setup)

If you want to run dependencies separately:

#### Step 1: Start Infrastructure

```bash
# Start only infrastructure services
docker-compose up -d postgres redis kafka zookeeper eureka-server
```

#### Step 2: Initialize Database

```bash
# Connect to PostgreSQL
psql -h localhost -U postgres -d uber_drivers

# Run initialization script
\i src/main/resources/db-init.sql

# Exit
\q
```

#### Step 3: Run the Application

```bash
# Build the application
mvn clean install

# Run with dev profile
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Or run the JAR directly
java -jar target/driver-service-1.0.0.jar --spring.profiles.active=dev
```

## Verify Installation

### 1. Check Service Health

```bash
# Service health check
curl http://localhost:8083/api/drivers/health

# Actuator health
curl http://localhost:8083/actuator/health
```

Expected response:
```json
{
  "status": "UP",
  "service": "driver-service"
}
```

### 2. Check Database Connection

```bash
# Connect to PostgreSQL
docker exec -it driver-service-postgres psql -U postgres -d uber_drivers

# Verify PostGIS extension
SELECT PostGIS_Version();

# Check tables
\dt

# Exit
\q
```

### 3. Check Redis Connection

```bash
# Connect to Redis
docker exec -it driver-service-redis redis-cli

# Test connection
PING
# Should return: PONG

# Exit
exit
```

### 4. Check Kafka Connection

```bash
# List topics
docker exec -it driver-service-kafka kafka-topics --list --bootstrap-server localhost:9092
```

## Test the API

### Register a Driver

```bash
curl -X POST http://localhost:8083/api/drivers \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 12345,
    "licenseNumber": "DL123456789",
    "licenseExpiry": "2026-12-31",
    "vehicleType": "SEDAN",
    "vehicleModel": "Toyota Camry",
    "vehiclePlate": "ABC1234",
    "vehicleYear": 2022,
    "vehicleColor": "Silver",
    "documents": [
      {
        "documentType": "DRIVERS_LICENSE",
        "documentUrl": "https://example.com/license.jpg"
      }
    ]
  }'
```

### Update Driver Status

```bash
curl -X PUT http://localhost:8083/api/drivers/1/status \
  -H "Content-Type: application/json" \
  -d '{"status": "AVAILABLE"}'
```

### Update Driver Location

```bash
curl -X PUT http://localhost:8083/api/drivers/1/location \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 37.7749,
    "longitude": -122.4194
  }'
```

### Find Nearby Drivers

```bash
curl -X POST http://localhost:8083/api/drivers/nearby \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 37.7749,
    "longitude": -122.4194,
    "radiusMeters": 5000,
    "limit": 10
  }'
```

## Import Postman Collection

A complete Postman collection is included for easy API testing:

1. Open Postman
2. Click Import
3. Select file: `postman_collection.json`
4. Start testing all endpoints

## Access Management UIs

Once running with docker-compose, you can access:

- **Driver Service**: http://localhost:8083
- **Eureka Dashboard**: http://localhost:8761
- **pgAdmin** (Database UI): http://localhost:5050
  - Email: admin@uber.com
  - Password: admin
- **Redis Commander**: http://localhost:8081
- **Kafka UI**: http://localhost:8080

## Common Issues & Solutions

### Issue: Port Already in Use

```bash
# Check what's using the port
lsof -i :8083

# Kill the process or change the port in application.yml
```

### Issue: Database Connection Failed

```bash
# Check if PostgreSQL is running
docker ps | grep postgres

# Check logs
docker logs driver-service-postgres

# Restart PostgreSQL
docker-compose restart postgres
```

### Issue: PostGIS Extension Not Found

```bash
# Manually install PostGIS extension
docker exec -it driver-service-postgres psql -U postgres -d uber_drivers -c "CREATE EXTENSION IF NOT EXISTS postgis;"
```

### Issue: Redis Connection Timeout

```bash
# Check if Redis is running
docker ps | grep redis

# Restart Redis
docker-compose restart redis
```

### Issue: Kafka Connection Failed

```bash
# Check Kafka and Zookeeper
docker ps | grep kafka

# Restart Kafka stack
docker-compose restart zookeeper kafka
```

## Development Workflow

### Making Changes

1. Modify code in your IDE
2. Rebuild: `mvn clean package`
3. Restart application: `mvn spring-boot:run`

Or use hot reload:

```bash
# Run with DevTools for auto-reload
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xdebug -Xrunjdwp:transport=dt_socket,server=y,suspend=n,address=5005"
```

### Running Tests

```bash
# Run all tests
mvn test

# Run specific test
mvn test -Dtest=DriverServiceTest

# Run with coverage
mvn clean test jacoco:report
```

### Viewing Logs

```bash
# Application logs
tail -f logs/driver-service.log

# Docker logs
docker-compose logs -f driver-service

# Specific service logs
docker-compose logs -f postgres
docker-compose logs -f redis
docker-compose logs -f kafka
```

## Monitoring Performance

### Database Performance

```bash
# Connect to database
docker exec -it driver-service-postgres psql -U postgres -d uber_drivers

# Check index usage
SELECT schemaname, tablename, indexname, idx_scan
FROM pg_stat_user_indexes
WHERE schemaname = 'public'
ORDER BY idx_scan DESC;

# Check table sizes
SELECT
    schemaname,
    tablename,
    pg_size_pretty(pg_total_relation_size(schemaname||'.'||tablename)) as size
FROM pg_stat_user_tables
ORDER BY pg_total_relation_size(schemaname||'.'||tablename) DESC;
```

### Redis Cache Stats

```bash
# Connect to Redis
docker exec -it driver-service-redis redis-cli

# Check cache stats
INFO stats

# View all keys
KEYS *

# Check specific cache
KEYS drivers::*
```

### Application Metrics

Visit: http://localhost:8083/actuator/metrics

Available metrics:
- `jvm.memory.used`
- `jvm.threads.live`
- `http.server.requests`
- `cache.gets`
- `cache.puts`

## Stopping Services

```bash
# Stop all services
docker-compose down

# Stop and remove volumes (clean slate)
docker-compose down -v

# Stop only the application
docker-compose stop driver-service
```

## Next Steps

1. **Read the full documentation**: See [README.md](README.md)
2. **Configure for production**: Update `application.yml` with production settings
3. **Set up monitoring**: Integrate with Prometheus and Grafana
4. **Scale the service**: Deploy multiple instances behind a load balancer
5. **Implement authentication**: Add Spring Security for API security

## Support

For issues or questions:
1. Check the [README.md](README.md) for detailed documentation
2. Review application logs
3. Check Docker container status
4. Verify all environment variables are set correctly

## Performance Testing

Generate test data for performance testing:

```bash
# Create 100 test drivers
for i in {1..100}; do
  curl -X POST http://localhost:8083/api/drivers \
    -H "Content-Type: application/json" \
    -d "{
      \"userId\": $i,
      \"licenseNumber\": \"DL$i\",
      \"licenseExpiry\": \"2026-12-31\",
      \"vehicleType\": \"SEDAN\",
      \"vehicleModel\": \"Test Car $i\",
      \"vehiclePlate\": \"TEST$i\",
      \"vehicleYear\": 2022,
      \"vehicleColor\": \"Silver\"
    }"
done
```

Happy coding!
