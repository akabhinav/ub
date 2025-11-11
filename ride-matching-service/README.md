# Ride Matching Service

An intelligent ride matching service for the Uber Clone platform that matches riders with the most suitable drivers using a sophisticated scoring algorithm.

## Features

### Core Functionality
- **Intelligent Matching Algorithm**: Scores drivers based on multiple factors
  - Distance to pickup location (40% weight)
  - Driver rating (30% weight)
  - Estimated time to pickup (20% weight)
  - Surge pricing consideration (10% weight)

- **Distributed Locking**: Uses Redis (Redisson) to prevent double-assignment of drivers
- **Concurrent Request Handling**: Efficiently processes multiple ride requests simultaneously
- **Automatic Retry Mechanism**: Retries matching for pending requests
- **Real-time Updates**: Kafka consumers listen for driver location and status changes

### Technical Features
- Spring Boot 3.1.5
- PostgreSQL database for persistent storage
- Redis for distributed locking
- Kafka for event-driven architecture
- Eureka for service discovery
- WebClient for inter-service communication

## Architecture

### Components

1. **RideMatchingController**: REST API endpoints
2. **RideMatchingService**: Core business logic
3. **MatchingAlgorithm**: Intelligent driver selection
4. **Kafka Consumers**: Listen to driver updates
5. **Distributed Locks**: Prevent race conditions

### Matching Algorithm

The matching algorithm evaluates each available driver and assigns a score (0-100) based on:

```
Total Score = (Distance Score × 0.40) +
              (Rating Score × 0.30) +
              (Time Score × 0.20) +
              (Surge Score × 0.10)
```

#### Scoring Details

- **Distance Score**: Closer drivers get higher scores (inverse normalized)
- **Rating Score**: Higher rated drivers get higher scores (0-5 stars)
- **Time Score**: Faster arrival time gets higher scores (inverse normalized)
- **Surge Score**: Lower surge multiplier gets slight preference

## API Endpoints

### 1. Request a Ride Match

**POST** `/api/rides/match`

Request body:
```json
{
  "riderId": 123,
  "pickupLat": 37.7749,
  "pickupLon": -122.4194,
  "dropoffLat": 37.7849,
  "dropoffLon": -122.4294,
  "vehicleType": "SEDAN",
  "pickupAddress": "123 Main St, San Francisco, CA",
  "dropoffAddress": "456 Market St, San Francisco, CA",
  "maxWaitTime": 300,
  "surgeMultiplier": 1.5,
  "estimatedFare": 25.50
}
```

Response (200 OK - Matched):
```json
{
  "requestId": 1,
  "riderId": 123,
  "matchedDriverId": 456,
  "driverName": "John Doe",
  "vehicleNumber": "ABC-1234",
  "vehicleType": "SEDAN",
  "driverRating": 4.8,
  "status": "MATCHED",
  "pickupLat": 37.7749,
  "pickupLon": -122.4194,
  "dropoffLat": 37.7849,
  "dropoffLon": -122.4294,
  "requestedAt": "2025-11-11T10:30:00",
  "matchedAt": "2025-11-11T10:30:05",
  "estimatedFare": 25.50,
  "distanceToPickupKm": 2.5,
  "estimatedTimeToPickupMinutes": 4,
  "matchScore": 87.5,
  "surgeMultiplier": 1.5,
  "message": "Ride matched successfully! Driver is on the way."
}
```

Response (202 Accepted - Pending):
```json
{
  "requestId": 1,
  "riderId": 123,
  "status": "PENDING",
  "message": "No drivers available at the moment. Retrying..."
}
```

### 2. Get Matching Status

**GET** `/api/rides/match/{requestId}`

Response (200 OK):
```json
{
  "requestId": 1,
  "riderId": 123,
  "matchedDriverId": 456,
  "status": "MATCHED",
  "matchedAt": "2025-11-11T10:30:05",
  ...
}
```

### 3. Cancel Ride Request

**DELETE** `/api/rides/match/{requestId}?reason=Changed my mind`

Response (200 OK):
```json
{
  "requestId": 1,
  "riderId": 123,
  "status": "CANCELLED",
  "message": "Ride request cancelled successfully"
}
```

### 4. Retry Matching

**POST** `/api/rides/match/{requestId}/retry`

Response (202 Accepted):
```
Retry initiated for ride request: 1
```

### 5. Health Check

**GET** `/api/rides/match/health`

Response (200 OK):
```
Ride Matching Service is running
```

## Configuration

### Database Configuration

Create PostgreSQL database:
```sql
CREATE DATABASE uber_matching;
```

The service will automatically create tables using JPA/Hibernate.

### Environment Variables

```properties
# PostgreSQL
spring.datasource.url=jdbc:postgresql://localhost:5432/uber_matching
spring.datasource.username=postgres
spring.datasource.password=postgres

# Redis
spring.data.redis.host=localhost
spring.data.redis.port=6379

# Kafka
spring.kafka.bootstrap-servers=localhost:9092

# Eureka
eureka.client.service-url.defaultZone=http://localhost:8761/eureka/
```

## Running the Service

### Prerequisites

- Java 17 or higher
- PostgreSQL 12+
- Redis 6+
- Kafka 3.0+
- Eureka Server (running on port 8761)
- Location Service (for driver data)

### Build and Run

```bash
# Build the project
mvn clean install

# Run the service
mvn spring-boot:run

# Or run the JAR
java -jar target/ride-matching-service-1.0.0.jar
```

The service will start on port **8085**.

## Kafka Topics

### Consumed Topics

1. **driver.location.update**: Driver location updates
   ```json
   {
     "driverId": 456,
     "latitude": 37.7749,
     "longitude": -122.4194,
     "status": "AVAILABLE"
   }
   ```

2. **driver.status.change**: Driver status changes
   ```json
   {
     "driverId": 456,
     "oldStatus": "BUSY",
     "newStatus": "AVAILABLE",
     "vehicleType": "SEDAN"
   }
   ```

### Produced Topics

1. **ride.matched**: Ride successfully matched
   ```json
   {
     "requestId": 1,
     "riderId": 123,
     "matchedDriverId": 456,
     "status": "MATCHED",
     ...
   }
   ```

## Distributed Locking

The service uses Redisson for distributed locking to prevent driver double-assignment:

```java
RLock lock = redissonClient.getLock("driver:lock:" + driverId);
try {
    boolean isLocked = lock.tryLock(5, 10, TimeUnit.SECONDS);
    if (isLocked) {
        // Assign driver to ride
    }
} finally {
    lock.unlock();
}
```

## Scheduled Tasks

### Expire Pending Requests

Runs every minute to expire ride requests that have been pending for more than 10 minutes:

```java
@Scheduled(fixedDelay = 60000)
public void expirePendingRequests()
```

## Monitoring

The service exposes actuator endpoints for monitoring:

- Health: `http://localhost:8085/actuator/health`
- Metrics: `http://localhost:8085/actuator/metrics`
- Prometheus: `http://localhost:8085/actuator/prometheus`

## Error Handling

The service includes comprehensive error handling:

- Validation errors (400 Bad Request)
- Not found errors (404 Not Found)
- Service unavailable (503 Service Unavailable)
- Internal server errors (500 Internal Server Error)

## Performance Considerations

1. **Connection Pooling**:
   - Database: HikariCP with max 20 connections
   - Redis: Jedis pool with max 20 connections

2. **Kafka Concurrency**:
   - 3 consumer threads per topic

3. **Request Timeout**:
   - WebClient timeout: 5 seconds
   - Lock wait timeout: 5 seconds

4. **Caching**:
   - Redis for distributed locks
   - Can be extended for driver location caching

## Integration with Other Services

### Location Service

The matching service calls Location Service to:
- Get nearby available drivers
- Check driver availability status

Endpoints used:
- `POST /api/location/drivers/nearby`
- `GET /api/location/drivers/{driverId}/available`

## Testing

```bash
# Run tests
mvn test

# Run with coverage
mvn clean test jacoco:report
```

## Logging

Logs are written to:
- Console: Real-time logs
- File: `logs/ride-matching-service.log` (10MB max, 30 days retention)

Log levels:
- Application: INFO
- SQL: DEBUG
- Kafka: WARN

## Future Enhancements

1. Machine learning-based driver selection
2. Predictive demand analysis
3. Dynamic surge pricing calculation
4. Driver preference learning
5. Route optimization integration
6. Multi-stop ride support
7. Shared ride matching
8. Priority matching for premium riders

## Support

For issues or questions, please contact the development team.

## License

Copyright © 2025 Uber Clone. All rights reserved.
