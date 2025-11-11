# Quick Start Guide

## Prerequisites

- Java 21
- Maven 3.8+
- Docker & Docker Compose
- 16GB RAM minimum
- 50GB disk space

## Option 1: Full Docker Compose (Recommended for Testing)

### 1. Start Everything

```bash
# Make scripts executable
chmod +x start.sh test-all-features.sh

# Build and start all services
./start.sh
```

This will:
- Build all 14 microservices
- Start all infrastructure (PostgreSQL, MongoDB, Redis, Kafka, Elasticsearch)
- Start Eureka service discovery
- Start all microservices
- Perform health checks

### 2. Verify Services

```bash
# Check Eureka dashboard
open http://localhost:8761

# Check API Gateway
curl http://localhost:8080/actuator/health

# View all services
docker-compose ps
```

### 3. Test All Features

```bash
./test-all-features.sh
```

### 4. Stop Everything

```bash
docker-compose down
```

## Option 2: Local Development (Individual Services)

### 1. Start Infrastructure Only

```bash
docker-compose up -d postgres-auth postgres-users postgres-drivers postgres-matching postgres-trips postgres-pricing postgres-payments postgres-ratings postgres-admin mongodb redis elasticsearch kafka zookeeper
```

### 2. Build All Services

```bash
mvn clean install -DskipTests
```

### 3. Start Services Individually

```bash
# Terminal 1: Service Discovery
cd service-discovery
mvn spring-boot:run

# Terminal 2: API Gateway
cd api-gateway
mvn spring-boot:run

# Terminal 3: Auth Service
cd auth-service
mvn spring-boot:run

# Terminal 4-14: Other services...
```

## Quick API Test Examples

### 1. Register a Rider

```bash
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "rider@test.com",
    "password": "Test1234!",
    "fullName": "John Rider",
    "phoneNumber": "+1234567890",
    "role": "RIDER"
  }'
```

Response:
```json
{
  "success": true,
  "data": {
    "accessToken": "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...",
    "refreshToken": "uuid-token",
    "userId": "user-uuid",
    "email": "rider@test.com",
    "fullName": "John Rider",
    "role": "RIDER"
  }
}
```

### 2. Register a Driver

```bash
curl -X POST http://localhost:8081/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "driver@test.com",
    "password": "Test1234!",
    "fullName": "Jane Driver",
    "phoneNumber": "+1234567891",
    "role": "DRIVER"
  }'
```

### 3. Login

```bash
curl -X POST http://localhost:8081/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "rider@test.com",
    "password": "Test1234!"
  }'
```

### 4. Update Driver Location

```bash
curl -X POST http://localhost:8084/api/locations/update \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "driver-123",
    "userType": "DRIVER",
    "latitude": 37.7749,
    "longitude": -122.4194,
    "speed": 15.5,
    "heading": 180
  }'
```

### 5. Get Fare Estimate

```bash
curl -X POST http://localhost:8087/api/pricing/estimate \
  -H "Content-Type: application/json" \
  -d '{
    "pickupLat": 37.7749,
    "pickupLon": -122.4194,
    "dropoffLat": 37.7849,
    "dropoffLon": -122.4094,
    "vehicleType": "SEDAN",
    "cityCode": "SF"
  }'
```

### 6. Find Nearby Drivers

```bash
curl "http://localhost:8084/api/locations/nearby?latitude=37.7749&longitude=-122.4194&radius=5000&vehicleType=SEDAN"
```

### 7. Request a Ride

```bash
curl -X POST http://localhost:8085/api/rides/match \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "riderId": "user-123",
    "pickupLat": 37.7749,
    "pickupLon": -122.4194,
    "dropoffLat": 37.7849,
    "dropoffLon": -122.4294,
    "vehicleType": "SEDAN",
    "pickupAddress": "123 Main St",
    "dropoffAddress": "456 Market St"
  }'
```

### 8. Submit Rating

```bash
curl -X POST http://localhost:8090/api/ratings \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "tripId": "trip-123",
    "raterId": "user-123",
    "ratedUserId": "driver-456",
    "ratedUserType": "DRIVER",
    "overallRating": 5,
    "cleanlinessRating": 5,
    "drivingRating": 5,
    "punctualityRating": 5,
    "communicationRating": 5,
    "comment": "Excellent service!",
    "tags": ["Professional", "Friendly", "Clean Car"]
  }'
```

## Service Ports Reference

| Service | Port | Purpose |
|---------|------|---------|
| Eureka Dashboard | 8761 | Service registry |
| API Gateway | 8080 | Main entry point |
| Auth Service | 8081 | Authentication |
| User Service | 8082 | User management |
| Driver Service | 8083 | Driver management |
| Location Service | 8084 | Real-time tracking |
| Ride Matching | 8085 | Intelligent matching |
| Trip Service | 8086 | Trip lifecycle |
| Pricing Service | 8087 | Dynamic pricing |
| Payment Service | 8088 | Payment processing |
| Notification Service | 8089 | Notifications |
| Rating Service | 8090 | Reviews & ratings |
| Admin Service | 8091 | Platform management |

## Infrastructure Ports

| Service | Port | Credentials |
|---------|------|-------------|
| PostgreSQL (Auth) | 5432 | postgres/postgres |
| PostgreSQL (Users) | 5433 | postgres/postgres |
| PostgreSQL (Drivers) | 5434 | postgres/postgres |
| PostgreSQL (Matching) | 5435 | postgres/postgres |
| PostgreSQL (Trips) | 5436 | postgres/postgres |
| PostgreSQL (Pricing) | 5437 | postgres/postgres |
| PostgreSQL (Payments) | 5438 | postgres/postgres |
| PostgreSQL (Ratings) | 5439 | postgres/postgres |
| PostgreSQL (Admin) | 5440 | postgres/postgres |
| MongoDB | 27017 | No auth (dev) |
| Redis | 6379 | No auth (dev) |
| Elasticsearch | 9200 | No auth (dev) |
| Kafka | 9092 | No auth (dev) |
| Zookeeper | 2181 | No auth (dev) |

## Troubleshooting

### Services not starting

```bash
# Check logs
docker-compose logs -f service-name

# Restart a specific service
docker-compose restart service-name

# Rebuild a service
docker-compose up -d --build service-name
```

### Database connection issues

```bash
# Check if databases are running
docker-compose ps | grep postgres

# Restart databases
docker-compose restart postgres-auth postgres-users postgres-drivers
```

### Port conflicts

```bash
# Check what's using a port
lsof -i :8080

# Kill process using port
kill -9 PID
```

### Clear all data and restart

```bash
# Stop everything
docker-compose down -v

# Remove volumes
docker volume prune

# Start fresh
./start.sh
```

## Performance Tuning

### For development (low resources):

Edit `docker-compose.yml` and reduce:
- Kafka partitions: 3 instead of 10
- MongoDB cache: 1GB instead of 2GB
- Redis maxmemory: 1GB instead of 2GB
- Elasticsearch heap: 512MB instead of 1GB

### For production testing:

- Increase database connection pools
- Add more service replicas
- Enable caching aggressively
- Use production profiles

## Next Steps

1. **Explore Eureka Dashboard**: http://localhost:8761
2. **Test APIs**: Use the curl examples above
3. **Run Integration Tests**: `./test-all-features.sh`
4. **Check Logs**: `docker-compose logs -f [service]`
5. **Monitor Health**: `curl http://localhost:PORT/actuator/health`

## Additional Resources

- Full Documentation: See README.md
- API Documentation: Visit http://localhost:PORT/swagger-ui.html for each service
- Monitoring: See docker-compose-monitoring.yml for Prometheus/Grafana setup
