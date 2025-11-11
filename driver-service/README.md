# Driver Service

The Driver Service is a core microservice in the Uber platform responsible for managing driver profiles, vehicle information, location tracking, and driver-rider matching through geospatial queries.

## Features

- **Driver Registration & Profile Management**: Complete driver onboarding with vehicle and document management
- **Real-time Location Tracking**: High-performance location updates with PostGIS geospatial indexing
- **Nearby Driver Search**: Efficient geospatial queries to find available drivers within specified radius
- **Document Verification**: Multi-stage verification process for driver credentials
- **Status Management**: Real-time driver availability tracking (AVAILABLE, BUSY, OFFLINE)
- **Performance Optimized**: Designed to handle 9+ million drivers with sub-second query times
- **Event-Driven Architecture**: Kafka integration for real-time event streaming
- **Distributed Caching**: Redis caching for frequently accessed data

## Architecture

### Technology Stack
- **Framework**: Spring Boot 3.2.0
- **Database**: PostgreSQL with PostGIS extension
- **Caching**: Redis
- **Message Broker**: Apache Kafka
- **Service Discovery**: Netflix Eureka
- **Build Tool**: Maven

### Key Components
1. **Entity Layer**: Driver and DriverDocument JPA entities
2. **Repository Layer**: Spring Data JPA with custom geospatial queries
3. **Service Layer**: Business logic with caching strategies
4. **Controller Layer**: RESTful API endpoints
5. **Event Layer**: Kafka producers for driver events

## Database Schema

### Drivers Table
- Primary driver information including personal, vehicle, and location data
- PostGIS Point column for efficient geospatial queries
- Comprehensive indexing strategy for optimal query performance

### Driver Documents Table
- Verification documents (license, registration, insurance, etc.)
- Document approval workflow tracking

### Performance Optimizations
- **GIST Spatial Index** on location column for O(log n) proximity searches
- **Partial Indexes** for frequently queried subsets (available drivers)
- **Composite Indexes** for common query patterns
- **Connection Pooling** with HikariCP (50 max connections)
- **Query Optimization** with native PostGIS functions

## API Endpoints

### Driver Management

#### Register Driver
```http
POST /api/drivers
Content-Type: application/json

{
  "userId": 12345,
  "licenseNumber": "DL123456789",
  "licenseExpiry": "2026-12-31",
  "vehicleType": "SEDAN",
  "vehicleModel": "Toyota Camry",
  "vehiclePlate": "ABC1234",
  "vehicleYear": 2022,
  "vehicleColor": "Silver",
  "bankAccountInfo": "...",
  "documents": [
    {
      "documentType": "DRIVERS_LICENSE",
      "documentUrl": "https://s3.../license.jpg"
    }
  ]
}
```

#### Get Driver Profile
```http
GET /api/drivers/{id}
```

#### Update Driver Status
```http
PUT /api/drivers/{id}/status
Content-Type: application/json

{
  "status": "AVAILABLE"
}
```

### Location Tracking

#### Update Driver Location
```http
PUT /api/drivers/{id}/location
Content-Type: application/json

{
  "latitude": 37.7749,
  "longitude": -122.4194
}
```

### Nearby Driver Search

#### Find Nearby Drivers (POST)
```http
POST /api/drivers/nearby
Content-Type: application/json

{
  "latitude": 37.7749,
  "longitude": -122.4194,
  "radiusMeters": 5000,
  "vehicleType": "SEDAN",
  "limit": 10
}
```

#### Find Nearby Drivers (GET)
```http
GET /api/drivers/nearby?latitude=37.7749&longitude=-122.4194&radiusMeters=5000&vehicleType=SEDAN&limit=10
```

### Verification

#### Verify Driver
```http
PUT /api/drivers/{id}/verify
Content-Type: application/json

{
  "verifiedBy": 99999
}
```

#### Verify Document
```http
PUT /api/drivers/documents/{documentId}/verify
Content-Type: application/json

{
  "verifiedBy": 99999,
  "approved": true,
  "rejectionReason": null
}
```

### Statistics

#### Get Driver Statistics
```http
GET /api/drivers/statistics
```

Response:
```json
{
  "totalDrivers": 9000000,
  "availableDrivers": 150000,
  "busyDrivers": 50000,
  "offlineDrivers": 8800000
}
```

## Configuration

### Database Setup

1. Install PostgreSQL and PostGIS:
```bash
# Ubuntu/Debian
sudo apt-get install postgresql postgresql-contrib postgis

# Create database
createdb uber_drivers

# Enable PostGIS extension
psql uber_drivers -c "CREATE EXTENSION postgis;"
```

2. Run initialization script:
```bash
psql uber_drivers < src/main/resources/db-init.sql
```

### Redis Setup

```bash
# Install Redis
sudo apt-get install redis-server

# Start Redis
redis-server
```

### Kafka Setup

```bash
# Download and start Kafka
bin/kafka-server-start.sh config/server.properties

# Topics are auto-created by the application
```

### Environment Variables

```bash
# Database
export DB_USERNAME=postgres
export DB_PASSWORD=your_password

# Redis
export REDIS_HOST=localhost
export REDIS_PORT=6379
export REDIS_PASSWORD=

# Kafka
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Eureka
export EUREKA_SERVER_URL=http://localhost:8761/eureka/
```

## Performance Considerations

### Geospatial Query Optimization

The service uses PostGIS's `ST_DWithin` function with geography type for accurate distance calculations:

```sql
SELECT * FROM drivers
WHERE ST_DWithin(
    current_location::geography,
    ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::geography,
    radius_meters
)
ORDER BY ST_Distance(
    current_location::geography,
    ST_SetSRID(ST_MakePoint(longitude, latitude), 4326)::geography
) ASC;
```

### Caching Strategy

- **Driver Profiles**: 5-minute TTL
- **Available Drivers List**: 1-minute TTL
- **Nearby Drivers**: 30-second TTL
- **Statistics**: 2-minute TTL

### Scaling for 9+ Million Drivers

1. **Database Partitioning**: Consider partitioning by geographic region for extreme scale
2. **Read Replicas**: Use PostgreSQL read replicas for query distribution
3. **Redis Cluster**: Deploy Redis in cluster mode for distributed caching
4. **Kafka Partitioning**: 20 partitions for location events, 10 for status events
5. **Connection Pooling**: HikariCP configured for optimal connection management

## Monitoring

### Health Check
```http
GET /api/drivers/health
```

### Actuator Endpoints
```http
GET /actuator/health
GET /actuator/metrics
GET /actuator/prometheus
```

### Key Metrics to Monitor

- Average location update latency
- Nearby driver query response time
- Cache hit ratio
- Database connection pool usage
- Kafka producer lag
- Active driver count by status

## Event Streaming

### Kafka Topics

1. **driver-events**: Driver registration, verification events
2. **driver-status-events**: Status changes (AVAILABLE, BUSY, OFFLINE)
3. **driver-location-events**: Real-time location updates (high volume)
4. **driver-document-events**: Document verification events

### Event Formats

#### Driver Status Change Event
```json
{
  "driverId": 12345,
  "oldStatus": "OFFLINE",
  "newStatus": "AVAILABLE",
  "timestamp": "2025-11-11T10:30:00"
}
```

#### Location Update Event
```json
{
  "driverId": 12345,
  "latitude": 37.7749,
  "longitude": -122.4194,
  "timestamp": "2025-11-11T10:30:00"
}
```

## Building and Running

### Build
```bash
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

### Run with Profile
```bash
# Development
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production
mvn spring-boot:run -Dspring-boot.run.profiles=prod
```

### Docker
```bash
# Build image
docker build -t uber/driver-service:1.0.0 .

# Run container
docker run -p 8083:8083 \
  -e DB_USERNAME=postgres \
  -e DB_PASSWORD=password \
  uber/driver-service:1.0.0
```

## Testing

### Sample Requests

1. **Register a driver**:
```bash
curl -X POST http://localhost:8083/api/drivers \
  -H "Content-Type: application/json" \
  -d '{
    "userId": 12345,
    "licenseNumber": "DL123456",
    "licenseExpiry": "2026-12-31",
    "vehicleType": "SEDAN",
    "vehicleModel": "Honda Accord",
    "vehiclePlate": "XYZ9876",
    "vehicleYear": 2023,
    "vehicleColor": "Black"
  }'
```

2. **Update location**:
```bash
curl -X PUT http://localhost:8083/api/drivers/1/location \
  -H "Content-Type: application/json" \
  -d '{
    "latitude": 37.7749,
    "longitude": -122.4194
  }'
```

3. **Find nearby drivers**:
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

## Troubleshooting

### PostGIS Not Installed
```
Error: org.hibernate.spatial.dialect.postgis.PostgisDialect not found
Solution: Install PostGIS extension in PostgreSQL
```

### Slow Geospatial Queries
```
Issue: Nearby driver queries taking > 1 second
Solutions:
1. Ensure GIST index exists: SELECT * FROM pg_indexes WHERE tablename='drivers';
2. Run VACUUM ANALYZE on drivers table
3. Check query plan: EXPLAIN ANALYZE <your query>
```

### Redis Connection Issues
```
Issue: Unable to connect to Redis
Solution: Check Redis is running and accessible at configured host/port
```

## Contributing

1. Follow existing code structure and patterns
2. Add unit tests for new features
3. Update API documentation for endpoint changes
4. Consider performance implications for high-scale scenarios

## License

Copyright © 2025 Uber Technologies
