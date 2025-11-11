# Location Service

Real-time location tracking service for the Uber platform using MongoDB geospatial queries, WebSocket broadcasting, and Kafka event streaming.

## Features

- **Real-time Location Tracking**: High-frequency location updates (supports millions per minute)
- **MongoDB Geospatial Queries**: Uses 2dsphere indexes for efficient nearby driver searches
- **WebSocket Broadcasting**: Real-time location updates pushed to clients
- **Kafka Event Streaming**: Location updates published for downstream processing
- **Redis Caching**: Fast access to latest user locations
- **Location History**: Track user movement over time
- **Ride Tracking**: Complete location history for rides
- **TTL Indexes**: Automatic cleanup of old location data

## Architecture

### Tech Stack
- **Spring Boot**: 3.x
- **MongoDB**: Geospatial database with 2dsphere indexes
- **Redis**: Location caching
- **Kafka**: Event streaming
- **WebSocket**: Real-time communication
- **Eureka**: Service discovery

### Database Design

#### LocationUpdate Document
```json
{
  "_id": "location_id",
  "userId": "user_123",
  "userType": "DRIVER",
  "latitude": 37.7749,
  "longitude": -122.4194,
  "location": {
    "type": "Point",
    "coordinates": [-122.4194, 37.7749]
  },
  "speed": 45.5,
  "heading": 180.0,
  "accuracy": 10.0,
  "timestamp": "2025-11-11T10:30:00",
  "rideId": "ride_456",
  "isOnline": true,
  "expiresAt": "2025-11-18T10:30:00"
}
```

### Indexes
- **Geospatial Index**: 2dsphere on `location` field
- **Compound Index**: `userId + timestamp`
- **Compound Index**: `rideId + timestamp`
- **Single Indexes**: `userId`, `userType`, `timestamp`
- **TTL Index**: `expiresAt` (7-day retention)

## API Endpoints

### REST API

#### Update Location
```http
POST /api/locations/update
Content-Type: application/json

{
  "userId": "driver_123",
  "userType": "DRIVER",
  "latitude": 37.7749,
  "longitude": -122.4194,
  "speed": 45.5,
  "heading": 180.0,
  "accuracy": 10.0,
  "rideId": "ride_456",
  "isOnline": true
}
```

#### Get Location History
```http
GET /api/locations/history/{userId}?startTime=2025-11-11T00:00:00&endTime=2025-11-11T23:59:59&limit=100
```

#### Find Nearby Drivers
```http
GET /api/locations/nearby?latitude=37.7749&longitude=-122.4194&radiusMeters=5000&limit=50
```

#### Get Driver Location
```http
GET /api/locations/driver/{driverId}
```

#### Get Rider Location
```http
GET /api/locations/rider/{riderId}
```

#### Track Ride
```http
GET /api/locations/ride/{rideId}
```

### WebSocket API

#### Connect
```javascript
const socket = new SockJS('http://localhost:8084/ws/location');
const stompClient = Stomp.over(socket);
```

#### Subscribe to User Location
```javascript
stompClient.subscribe('/topic/location/driver_123', (message) => {
  const location = JSON.parse(message.body);
  console.log('Location update:', location);
});
```

#### Subscribe to Ride Tracking
```javascript
stompClient.subscribe('/topic/ride/ride_456', (message) => {
  const location = JSON.parse(message.body);
  console.log('Ride location update:', location);
});
```

#### Subscribe to Nearby Drivers
```javascript
stompClient.subscribe('/topic/drivers/nearby', (message) => {
  const driver = JSON.parse(message.body);
  console.log('Driver online:', driver);
});
```

## Performance Optimization

### High-Frequency Updates
- **Kafka Batching**: 16KB batches with 10ms linger time
- **Compression**: Snappy compression for Kafka messages
- **Connection Pooling**: MongoDB connection pool (10-100 connections)
- **Redis Caching**: 5-minute TTL for latest locations
- **Async Processing**: Non-blocking Kafka and WebSocket operations

### Geospatial Query Optimization
- **2dsphere Index**: Efficient proximity searches
- **Aggregation Pipeline**: $geoNear for sorted distance results
- **Query Limits**: Configurable result limits (default 50 drivers)
- **Radius Constraints**: Maximum search radius (50km)

## Configuration

### application.yml
```yaml
server:
  port: 8084

spring:
  data:
    mongodb:
      uri: mongodb://localhost:27017
      database: uber_locations

  redis:
    host: localhost
    port: 6379

  kafka:
    bootstrap-servers: localhost:9092

location:
  cache:
    ttl-minutes: 5
  history:
    default-limit: 100
  nearby:
    default-radius-meters: 5000
    max-radius-meters: 50000
```

## Running the Service

### Prerequisites
- Java 17+
- Maven 3.9+
- MongoDB 5.0+
- Redis 6.0+
- Kafka 3.0+

### Local Development
```bash
# Start dependencies
docker-compose up -d mongodb redis kafka

# Run service
mvn spring-boot:run
```

### Docker
```bash
# Build image
docker build -t uber/location-service:1.0.0 .

# Run container
docker run -p 8084:8084 \
  -e SPRING_DATA_MONGODB_URI=mongodb://mongodb:27017 \
  -e SPRING_REDIS_HOST=redis \
  -e SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka:9092 \
  uber/location-service:1.0.0
```

## Monitoring

### Health Check
```http
GET /api/locations/health
```

### Actuator Endpoints
- `/actuator/health` - Service health
- `/actuator/metrics` - Service metrics
- `/actuator/prometheus` - Prometheus metrics

## Scaling Considerations

### Horizontal Scaling
- Stateless service design
- Redis for shared cache
- Kafka for distributed event streaming
- MongoDB replica set for high availability

### Data Management
- TTL indexes for automatic cleanup (7-day retention)
- Scheduled cleanup job for edge cases
- Configurable retention policies

### Performance Metrics
- Target: 1M+ location updates per minute
- Latency: < 100ms for location updates
- WebSocket broadcast: < 50ms
- Nearby driver search: < 200ms

## License
Copyright © 2025 Uber Technologies, Inc.
