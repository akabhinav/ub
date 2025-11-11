# Pricing Service - Quick Start Guide

This guide will help you get the Pricing Service up and running quickly.

## Prerequisites

- Java 17 or higher
- Maven 3.6+
- PostgreSQL 15+ with PostGIS extension
- Redis 7+
- Docker and Docker Compose (optional, for containerized deployment)

## Quick Start with Docker Compose

The fastest way to get started is using Docker Compose:

### 1. Start All Services
```bash
cd /home/user/ub/pricing-service
docker-compose up -d
```

This will start:
- PostgreSQL with PostGIS (port 5432)
- Redis (port 6379)
- Pricing Service (port 8087)

### 2. Check Service Health
```bash
curl http://localhost:8087/api/pricing/health
```

Expected response:
```json
{
  "status": "UP",
  "service": "pricing-service",
  "timestamp": "2024-01-15T10:30:00"
}
```

### 3. Test the Service
```bash
# Get surge info for a location
curl -X GET "http://localhost:8087/api/pricing/surge?latitude=37.7749&longitude=-122.4194"

# Calculate a fare
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"
```

## Manual Setup (Without Docker)

### 1. Setup PostgreSQL with PostGIS

```bash
# Install PostgreSQL and PostGIS
sudo apt-get update
sudo apt-get install postgresql-15 postgresql-15-postgis-3

# Start PostgreSQL
sudo systemctl start postgresql

# Create database and enable PostGIS
sudo -u postgres psql << EOF
CREATE DATABASE uber_pricing;
\c uber_pricing
CREATE EXTENSION postgis;
EOF

# Initialize database
psql -U postgres -d uber_pricing -f src/main/resources/db/init.sql
```

### 2. Setup Redis

```bash
# Install Redis
sudo apt-get install redis-server

# Start Redis
sudo systemctl start redis-server

# Test Redis
redis-cli ping
# Should return: PONG
```

### 3. Build and Run the Service

```bash
# Build the application
mvn clean package

# Run with dev profile
java -jar -Dspring.profiles.active=dev target/pricing-service-1.0.0.jar

# Or use Maven Spring Boot plugin
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### 4. Verify Service is Running

```bash
# Check logs
tail -f logs/pricing-service.log

# Test health endpoint
curl http://localhost:8087/api/pricing/health
```

## Initial Data Setup

The database initialization script (`src/main/resources/db/init.sql`) automatically creates:

1. **Pricing Rules** for 3 cities (SF, NY, LA) with 4 vehicle types each:
   - SEDAN
   - SUV
   - PREMIUM
   - BIKE

2. **Surge Pricing Areas** for San Francisco:
   - Downtown (HIGH demand, 1.5x)
   - Financial District (MEDIUM demand, 1.2x)
   - SFO Airport (VERY_HIGH demand, 2.0x)

## Basic Usage Examples

### 1. Get Available Vehicle Types
```bash
curl -X GET "http://localhost:8087/api/pricing/vehicle-types?cityCode=SF"
```

### 2. Get Pricing Rules for a City
```bash
curl -X GET "http://localhost:8087/api/pricing/rules?cityCode=SF"
```

### 3. Calculate Fare (Simple)
```bash
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=10&duration=20&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"
```

### 4. Calculate Fare with Promo Code
```bash
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=10&duration=20&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF&promoCode=FIRST10"
```

### 5. Get Fare Estimate (Detailed)
```bash
curl -X POST http://localhost:8087/api/pricing/estimate \
  -H "Content-Type: application/json" \
  -d '{
    "pickupLatitude": 37.7749,
    "pickupLongitude": -122.4194,
    "dropoffLatitude": 37.8049,
    "dropoffLongitude": -122.4094,
    "vehicleType": "SEDAN",
    "cityCode": "SF",
    "distanceKm": 5.2,
    "durationMinutes": 15
  }'
```

### 6. Update Surge Pricing (Admin)
```bash
curl -X POST http://localhost:8087/api/pricing/admin/surge/update \
  -H "Content-Type: application/json" \
  -d '{
    "areaName": "Downtown",
    "cityCode": "SF",
    "activeDrivers": 10,
    "activeRides": 25
  }'
```

## Understanding Surge Pricing

The surge pricing algorithm calculates multipliers based on demand/supply ratio:

| Active Rides | Active Drivers | Ratio | Multiplier | Demand Level |
|--------------|----------------|-------|------------|--------------|
| 10 | 15 | 0.67 | 1.0x | LOW |
| 15 | 15 | 1.0 | 1.0x | LOW |
| 20 | 15 | 1.33 | 1.2x | MEDIUM |
| 25 | 15 | 1.67 | 1.5x | HIGH |
| 30 | 15 | 2.0 | 2.0x | VERY_HIGH |
| 40 | 10 | 4.0 | 2.5x+ | VERY_HIGH |

### Testing Surge Scenarios

#### No Surge (Balanced Supply/Demand)
```bash
# Set balanced supply/demand
curl -X POST http://localhost:8087/api/pricing/admin/surge/update \
  -H "Content-Type: application/json" \
  -d '{"areaName": "Downtown", "cityCode": "SF", "activeDrivers": 20, "activeRides": 15}'

# Calculate fare
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5&duration=15&vehicleType=SEDAN&pickupLat=37.7850&pickupLon=-122.4050&cityCode=SF"
```

#### High Surge (High Demand)
```bash
# Set high demand
curl -X POST http://localhost:8087/api/pricing/admin/surge/update \
  -H "Content-Type: application/json" \
  -d '{"areaName": "Downtown", "cityCode": "SF", "activeDrivers": 10, "activeRides": 25}'

# Calculate fare with surge
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5&duration=15&vehicleType=SEDAN&pickupLat=37.7850&pickupLon=-122.4050&cityCode=SF"
```

## Available Promo Codes

The service includes these built-in promo codes for testing:

- `FIRST10`: 10% discount
- `SAVE20`: 20% discount
- `FLAT50`: $50 flat discount (or total fare, whichever is less)

## Monitoring

### Service Health
```bash
curl http://localhost:8087/api/pricing/health
```

### Spring Boot Actuator
```bash
# Health check
curl http://localhost:8087/actuator/health

# Metrics
curl http://localhost:8087/actuator/metrics

# Prometheus metrics
curl http://localhost:8087/actuator/prometheus
```

### View Logs
```bash
tail -f logs/pricing-service.log
```

## Eureka Service Discovery

If you have Eureka Server running on port 8761, the Pricing Service will automatically register with it.

To disable Eureka (for standalone testing):
```yaml
# In application.yml
eureka:
  client:
    enabled: false
```

## Troubleshooting

### Database Connection Issues
```bash
# Check PostgreSQL is running
sudo systemctl status postgresql

# Check PostGIS extension
psql -U postgres -d uber_pricing -c "SELECT PostGIS_version();"

# Check database tables
psql -U postgres -d uber_pricing -c "\dt"
```

### Redis Connection Issues
```bash
# Check Redis is running
sudo systemctl status redis-server

# Test Redis connection
redis-cli ping

# Monitor Redis
redis-cli monitor
```

### Port Already in Use
```bash
# Check what's using port 8087
sudo lsof -i :8087

# Change port in application.yml
server:
  port: 8088
```

### View Application Logs
```bash
# View real-time logs
tail -f logs/pricing-service.log

# Search for errors
grep ERROR logs/pricing-service.log

# View startup logs
grep "Started PricingServiceApplication" logs/pricing-service.log
```

## Next Steps

1. Explore the full API documentation in [API_EXAMPLES.md](API_EXAMPLES.md)
2. Read the complete service documentation in [README.md](README.md)
3. Integrate with other microservices (Driver Service, Ride Service, etc.)
4. Implement additional promo code logic
5. Add ML-based surge prediction
6. Set up monitoring and alerting

## Clean Up

### Stop Docker Services
```bash
docker-compose down
```

### Stop Docker and Remove Data
```bash
docker-compose down -v
```

### Stop Manual Services
```bash
# Stop the Spring Boot application (Ctrl+C or)
pkill -f pricing-service

# Stop PostgreSQL
sudo systemctl stop postgresql

# Stop Redis
sudo systemctl stop redis-server
```

## Support

For issues or questions:
1. Check the logs: `logs/pricing-service.log`
2. Review API examples: `API_EXAMPLES.md`
3. Read the README: `README.md`
4. Check database initialization: `src/main/resources/db/init.sql`
