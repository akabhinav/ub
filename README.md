# Uber Clone - Enterprise-Level Ride-Sharing Platform

A production-ready, enterprise-level ride-sharing platform built with Java 21 and Spring Boot microservices architecture. Designed to handle **10 million active users** and **9 million drivers** with high availability, scalability, and performance.

## Architecture Overview

### Microservices Architecture

```
┌─────────────────────────────────────────────────────────────────┐
│                        API Gateway (8080)                        │
│              Rate Limiting, Circuit Breakers, JWT Auth           │
└────────────────────────────┬────────────────────────────────────┘
                             │
        ┌────────────────────┼────────────────────┐
        │                    │                    │
┌───────▼────────┐  ┌────────▼────────┐  ┌───────▼────────┐
│ Auth Service   │  │  User Service   │  │ Driver Service │
│    (8081)      │  │     (8082)      │  │    (8083)      │
└────────────────┘  └─────────────────┘  └────────────────┘
        │                    │                    │
┌───────▼────────┐  ┌────────▼────────┐  ┌───────▼────────┐
│Location Service│  │ Ride Matching   │  │  Trip Service  │
│    (8084)      │  │     (8085)      │  │    (8086)      │
└────────────────┘  └─────────────────┘  └────────────────┘
        │                    │                    │
┌───────▼────────┐  ┌────────▼────────┐  ┌───────▼────────┐
│Pricing Service │  │Payment Service  │  │Notification Svc│
│    (8087)      │  │     (8088)      │  │    (8089)      │
└────────────────┘  └─────────────────┘  └────────────────┘
        │                    │                    │
┌───────▼────────┐  ┌────────▼────────┐
│ Rating Service │  │  Admin Service  │
│    (8090)      │  │     (8091)      │
└────────────────┘  └─────────────────┘
        │
┌───────▼────────────────────────────────────────────┐
│        Service Discovery (Eureka - 8761)            │
└─────────────────────────────────────────────────────┘
```

## Features

### Core Services

#### 1. **Authentication Service** (Port 8081)
- JWT-based authentication
- Refresh token mechanism
- User registration and login
- Password encryption with BCrypt
- Redis-based token caching

#### 2. **User Service** (Port 8082)
- User profile management
- Profile updates and search
- Rating tracking
- Redis caching for performance
- Kafka event publishing

#### 3. **Driver Service** (Port 8083)
- Driver registration and verification
- Real-time driver status (AVAILABLE, BUSY, OFFLINE)
- Vehicle management
- **Geospatial queries** with PostGIS
- Document verification workflow
- Designed for 9 million drivers

#### 4. **Location Service** (Port 8084)
- Real-time location tracking with MongoDB
- **WebSocket** for live updates
- Geospatial 2dsphere indexes
- Location history
- Nearby driver search
- Handles millions of location updates per minute

#### 5. **Ride Matching Service** (Port 8085)
- Intelligent matching algorithm
- Multi-factor driver scoring (distance, rating, ETA, surge)
- **Distributed locking** with Redis (prevents double-assignment)
- Concurrent request handling
- Retry mechanism for failed matches

#### 6. **Trip Service** (Port 8086)
- Complete ride lifecycle management
- State machine with proper transitions
- Trip history and analytics
- **Pessimistic locking** for concurrent updates
- Kafka event publishing for all state changes

#### 7. **Pricing Service** (Port 8087)
- Dynamic surge pricing algorithm
- Demand/supply ratio calculation
- Multi-city and vehicle type support
- Promo code support
- PostGIS for geospatial surge areas
- Redis caching for pricing rules

#### 8. **Payment Service** (Port 8088)
- Multiple payment methods (Card, Wallet, UPI, Cash)
- **Idempotency** with Redis (prevents duplicate charges)
- Payment gateway integration (Stripe, PayPal)
- Refund support
- **Optimistic locking** for transactions
- Transaction history

#### 9. **Notification Service** (Port 8089)
- Multi-channel delivery (Email, SMS, Push, WebSocket)
- Firebase Cloud Messaging (FCM) integration
- Real-time notifications via WebSocket
- User preferences
- Kafka event-driven notifications

#### 10. **Rating Service** (Port 8090)
- Driver and rider reviews
- Weighted rating calculation
- Duplicate prevention (one rating per trip)
- Aggregated statistics
- Top-rated drivers
- Kafka integration for rating updates

#### 11. **Admin Service** (Port 8091)
- Platform management dashboard
- User and driver management
- Trip analytics and dispute resolution
- Revenue reporting
- System health monitoring
- **Elasticsearch** for advanced search
- Role-based access control (RBAC)
- Comprehensive audit logging

### Infrastructure

- **Service Discovery**: Eureka (Port 8761)
- **API Gateway**: Spring Cloud Gateway with rate limiting
- **Config Server**: Centralized configuration
- **Message Queue**: Apache Kafka for event streaming
- **Caching**: Redis for high-performance caching
- **Databases**:
  - PostgreSQL for transactional data
  - PostGIS for geospatial queries
  - MongoDB for location and logs
  - Elasticsearch for search and analytics

## Technology Stack

- **Language**: Java 21 (LTS)
- **Framework**: Spring Boot 3.2.1, Spring Cloud 2023.0.0
- **Databases**: PostgreSQL 15, MongoDB 7, Elasticsearch 8
- **Messaging**: Apache Kafka 7.5
- **Caching**: Redis 7
- **Service Discovery**: Netflix Eureka
- **API Gateway**: Spring Cloud Gateway
- **Security**: Spring Security, JWT (jjwt 0.12.3)
- **WebSocket**: STOMP over SockJS
- **Containerization**: Docker, Docker Compose
- **Orchestration**: Kubernetes (manifests included)
- **Monitoring**: Spring Boot Actuator, Prometheus, Grafana

## Getting Started

### Prerequisites

- Java 21
- Maven 3.8+
- Docker and Docker Compose
- 16GB RAM minimum
- 50GB disk space

### Quick Start with Docker Compose

```bash
# Clone the repository
cd /home/user/ub

# Build all services
mvn clean install -DskipTests

# Start all services
docker-compose up -d

# Check service status
docker-compose ps

# View logs
docker-compose logs -f api-gateway

# Stop all services
docker-compose down
```

### Individual Service Startup

```bash
# Start infrastructure first
docker-compose up -d postgres-auth postgres-users postgres-drivers postgres-matching postgres-trips postgres-pricing postgres-payments postgres-ratings postgres-admin mongodb redis elasticsearch kafka zookeeper

# Start service discovery
cd service-discovery
mvn spring-boot:run

# Start other services
cd ../auth-service
mvn spring-boot:run

# Repeat for other services...
```

## API Documentation

### Service Endpoints

| Service | Port | Health Check | Swagger UI |
|---------|------|--------------|------------|
| API Gateway | 8080 | http://localhost:8080/actuator/health | N/A |
| Auth Service | 8081 | http://localhost:8081/actuator/health | http://localhost:8081/swagger-ui.html |
| User Service | 8082 | http://localhost:8082/actuator/health | http://localhost:8082/swagger-ui.html |
| Driver Service | 8083 | http://localhost:8083/actuator/health | http://localhost:8083/swagger-ui.html |
| Location Service | 8084 | http://localhost:8084/actuator/health | http://localhost:8084/swagger-ui.html |
| Ride Matching | 8085 | http://localhost:8085/actuator/health | http://localhost:8085/swagger-ui.html |
| Trip Service | 8086 | http://localhost:8086/actuator/health | http://localhost:8086/swagger-ui.html |
| Pricing Service | 8087 | http://localhost:8087/actuator/health | http://localhost:8087/swagger-ui.html |
| Payment Service | 8088 | http://localhost:8088/actuator/health | http://localhost:8088/swagger-ui.html |
| Notification | 8089 | http://localhost:8089/actuator/health | http://localhost:8089/swagger-ui.html |
| Rating Service | 8090 | http://localhost:8090/actuator/health | http://localhost:8090/swagger-ui.html |
| Admin Service | 8091 | http://localhost:8091/actuator/health | http://localhost:8091/swagger-ui.html |
| Eureka | 8761 | http://localhost:8761 | N/A |

### Example API Calls

#### Register a User
```bash
curl -X POST http://localhost:8080/auth/register \
  -H "Content-Type: application/json" \
  -d '{
    "email": "rider@example.com",
    "password": "SecurePass123!",
    "fullName": "John Doe",
    "phoneNumber": "+1234567890",
    "role": "RIDER"
  }'
```

#### Login
```bash
curl -X POST http://localhost:8080/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "email": "rider@example.com",
    "password": "SecurePass123!"
  }'
```

#### Update Location
```bash
curl -X POST http://localhost:8080/api/locations/update \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "userId": "user-id",
    "userType": "DRIVER",
    "latitude": 37.7749,
    "longitude": -122.4194,
    "speed": 15.5,
    "heading": 180
  }'
```

#### Request a Ride
```bash
curl -X POST http://localhost:8080/api/rides/match \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer YOUR_JWT_TOKEN" \
  -d '{
    "riderId": "user-id",
    "pickupLat": 37.7749,
    "pickupLon": -122.4194,
    "dropoffLat": 37.7849,
    "dropoffLon": -122.4294,
    "vehicleType": "SEDAN"
  }'
```

## Scalability Features

### Designed for Massive Scale

- **10 Million Active Users**: Horizontal scaling, load balancing, caching
- **9 Million Drivers**: Geospatial indexing, partitioning, distributed queries
- **Millions of Location Updates/Min**: MongoDB with sharding, WebSocket clusters
- **High Availability**: Circuit breakers, fallbacks, health checks
- **Performance**: Redis caching, connection pooling, optimized queries

### Performance Optimizations

1. **Database**:
   - Connection pooling (HikariCP)
   - Strategic indexing (B-tree, GIST, 2dsphere)
   - Partitioning for large tables
   - Read replicas for scalability

2. **Caching**:
   - Multi-level caching (L1: Local, L2: Redis)
   - Cache-aside pattern
   - TTL-based expiration
   - Cache warming strategies

3. **Messaging**:
   - Kafka partitioning for parallel processing
   - Event-driven architecture
   - Async communication
   - Message compression

4. **Queries**:
   - Geospatial queries with PostGIS/MongoDB
   - Pagination for large datasets
   - Batch operations
   - Query optimization

## Testing

### Run All Tests
```bash
mvn clean test
```

### Integration Tests
```bash
mvn clean verify -P integration-tests
```

### Load Testing with Gatling
```bash
cd load-tests
mvn gatling:test
```

## Monitoring and Observability

### Actuator Endpoints

All services expose:
- `/actuator/health` - Health status
- `/actuator/metrics` - Prometheus metrics
- `/actuator/info` - Service information

### Prometheus + Grafana

```bash
# Start monitoring stack
docker-compose -f docker-compose-monitoring.yml up -d

# Access Grafana
http://localhost:3000
```

## Deployment

### Kubernetes

```bash
# Apply Kubernetes manifests
kubectl apply -f kubernetes/

# Check deployment status
kubectl get pods -n uber-platform

# Scale services
kubectl scale deployment driver-service --replicas=5 -n uber-platform
```

### Environment Variables

Key environment variables for production:

```bash
# Database
SPRING_DATASOURCE_URL=jdbc:postgresql://prod-db:5432/uber_db
SPRING_DATASOURCE_USERNAME=uber_user
SPRING_DATASOURCE_PASSWORD=secure_password

# Redis
SPRING_DATA_REDIS_HOST=prod-redis
SPRING_DATA_REDIS_PORT=6379

# Kafka
SPRING_KAFKA_BOOTSTRAP_SERVERS=kafka-1:9092,kafka-2:9092,kafka-3:9092

# Eureka
EUREKA_CLIENT_SERVICEURL_DEFAULTZONE=http://eureka:8761/eureka/

# JWT
JWT_SECRET=YourProductionSecretKey256BitsMinimum

# Monitoring
MANAGEMENT_METRICS_EXPORT_PROMETHEUS_ENABLED=true
```

## Security

- JWT-based authentication
- Password encryption with BCrypt
- Rate limiting (100 req/min default)
- Input validation
- SQL injection prevention (PreparedStatements)
- XSS protection
- CORS configuration
- Role-based access control (RBAC)
- Audit logging

## Project Structure

```
uber-platform/
├── api-gateway/              # API Gateway with rate limiting
├── auth-service/             # Authentication service
├── user-service/             # User management
├── driver-service/           # Driver management
├── location-service/         # Real-time tracking
├── ride-matching-service/    # Intelligent matching
├── trip-service/             # Trip lifecycle
├── pricing-service/          # Dynamic pricing
├── payment-service/          # Payment processing
├── notification-service/     # Multi-channel notifications
├── rating-service/           # Reviews and ratings
├── admin-service/            # Platform management
├── service-discovery/        # Eureka server
├── config-server/            # Configuration server
├── common/                   # Shared utilities
├── docker-compose.yml        # Local development
├── kubernetes/               # K8s manifests
├── load-tests/               # Performance tests
└── pom.xml                   # Parent POM
```

## Contributing

1. Fork the repository
2. Create a feature branch
3. Commit your changes
4. Push to the branch
5. Create a Pull Request

## License

This project is licensed under the MIT License.

## Support

For issues and questions:
- Open an issue on GitHub
- Contact: support@uber-clone.com

## Acknowledgments

Built with Java 21, Spring Boot 3.2.1, and modern microservices architecture principles.
