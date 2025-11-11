# User Service

A production-ready microservice for managing users in the Uber platform. Built with Spring Boot 3.2.1, Java 21, and following enterprise-grade best practices.

## Overview

The User Service handles all user-related operations including profile management, user search, ratings, and ride statistics. It integrates with Redis for caching, Kafka for event-driven communication, and Eureka for service discovery.

## Features

- **User Profile Management**: Create, read, update user profiles
- **Search Functionality**: Search users by name, email, or phone
- **Rating System**: Track and update user ratings
- **Ride Statistics**: Maintain user ride count and history
- **Redis Caching**: High-performance caching for frequently accessed data
- **Event-Driven Architecture**: Kafka integration for async communication
- **Service Discovery**: Eureka client for microservices registration
- **Connection Pooling**: HikariCP for optimal database performance
- **Production-Ready**: Comprehensive error handling, validation, and monitoring

## Technology Stack

- **Java**: 21 (with preview features enabled)
- **Spring Boot**: 3.2.1
- **Spring Cloud**: 2023.0.0
- **Database**: PostgreSQL with JPA/Hibernate
- **Cache**: Redis with Lettuce client
- **Messaging**: Apache Kafka
- **Service Discovery**: Netflix Eureka
- **Build Tool**: Maven
- **Additional Libraries**: Lombok, Jackson, Micrometer, Actuator

## Architecture

```
user-service/
├── src/main/java/com/uber/user/
│   ├── UserServiceApplication.java
│   ├── config/
│   │   ├── KafkaConfig.java
│   │   └── RedisConfig.java
│   ├── controller/
│   │   └── UserController.java
│   ├── dto/
│   │   ├── UpdateProfileRequest.java
│   │   └── UserProfileDTO.java
│   ├── exception/
│   │   ├── DuplicateUserException.java
│   │   ├── GlobalExceptionHandler.java
│   │   └── UserNotFoundException.java
│   ├── model/
│   │   ├── Address.java
│   │   └── User.java
│   ├── repository/
│   │   └── UserRepository.java
│   └── service/
│       └── UserService.java
└── src/main/resources/
    ├── application.yml
    └── db/
        └── init.sql
```

## Prerequisites

- Java 21 or higher
- Maven 3.8+
- PostgreSQL 14+
- Redis 6.0+
- Apache Kafka 3.0+
- Eureka Server (running on port 8761)

## Database Setup

### PostgreSQL

```bash
# Create database
createdb uber_users

# Or using psql
psql -U postgres
CREATE DATABASE uber_users;

# Run initialization script
psql -U postgres -d uber_users -f src/main/resources/db/init.sql
```

### Redis

```bash
# Start Redis server
redis-server

# Or with Docker
docker run -d -p 6379:6379 redis:latest
```

### Kafka

```bash
# Start Zookeeper
bin/zookeeper-server-start.sh config/zookeeper.properties

# Start Kafka
bin/kafka-server-start.sh config/server.properties
```

## Configuration

The service configuration is in `src/main/resources/application.yml`. Key configurations:

- **Server Port**: 8082
- **Database**: PostgreSQL on localhost:5432/uber_users
- **Redis**: localhost:6379
- **Kafka**: localhost:9092
- **Eureka**: http://localhost:8761/eureka/

### Environment Variables

You can override configuration using environment variables:

```bash
export DB_HOST=localhost
export DB_PORT=5432
export DB_NAME=uber_users
export DB_USERNAME=postgres
export DB_PASSWORD=postgres
export REDIS_HOST=localhost
export REDIS_PORT=6379
export KAFKA_BOOTSTRAP_SERVERS=localhost:9092
export EUREKA_SERVER_URL=http://localhost:8761/eureka/
```

## Building the Service

```bash
# Clean and build
mvn clean package

# Build without tests
mvn clean package -DskipTests

# Run tests only
mvn test
```

## Running the Service

### Using Maven

```bash
mvn spring-boot:run
```

### Using Java

```bash
java -jar target/user-service-1.0.0.jar
```

### With Custom Profile

```bash
# Development
mvn spring-boot:run -Dspring-boot.run.profiles=dev

# Production
java -jar target/user-service-1.0.0.jar --spring.profiles.active=prod
```

## API Endpoints

### User Management

#### Get User by ID
```http
GET /api/users/{id}
Response: 200 OK
{
  "id": 1,
  "email": "john.doe@example.com",
  "phone": "+11234567890",
  "fullName": "John Doe",
  "profilePicture": "https://example.com/profile.jpg",
  "dateOfBirth": "1990-05-15",
  "address": {
    "street": "123 Main St",
    "city": "New York",
    "state": "NY",
    "country": "USA",
    "postalCode": "10001"
  },
  "preferredLanguage": "en",
  "preferredPaymentMethod": "credit_card",
  "rating": 4.8,
  "totalRides": 150,
  "createdAt": "2024-01-01T10:00:00",
  "updatedAt": "2024-01-15T14:30:00"
}
```

#### Update User Profile
```http
PUT /api/users/{id}
Content-Type: application/json

{
  "fullName": "John Updated Doe",
  "phone": "+11234567899",
  "address": {
    "street": "456 New St",
    "city": "Boston",
    "state": "MA",
    "country": "USA",
    "postalCode": "02101"
  }
}

Response: 200 OK (Updated UserProfileDTO)
```

#### Get User Profile by Email or Phone
```http
GET /api/users/profile?email=john.doe@example.com
GET /api/users/profile?phone=+11234567890

Response: 200 OK (UserProfileDTO)
```

#### Search Users
```http
GET /api/users/search?q=john

Response: 200 OK
[
  { UserProfileDTO },
  { UserProfileDTO }
]
```

#### Get All Users
```http
GET /api/users

Response: 200 OK
[
  { UserProfileDTO },
  ...
]
```

#### Get Top-Rated Users
```http
GET /api/users/top-rated?minRating=4.5

Response: 200 OK
[
  { UserProfileDTO },
  ...
]
```

### Internal Endpoints

#### Increment Total Rides
```http
POST /api/users/{id}/rides/increment

Response: 204 No Content
```

#### Update User Rating
```http
PUT /api/users/{id}/rating?rating=4.9

Response: 204 No Content
```

## Health Checks

```bash
# Health endpoint
curl http://localhost:8082/actuator/health

# Metrics
curl http://localhost:8082/actuator/metrics

# Prometheus metrics
curl http://localhost:8082/actuator/prometheus
```

## Caching Strategy

The service uses Redis for caching with the following configuration:

- **users cache**: TTL 15 minutes
- **userProfiles cache**: TTL 10 minutes

Cache is automatically invalidated on updates using `@CacheEvict` annotation.

## Kafka Topics

The service publishes events to the following Kafka topics:

- `user-created`: When a new user is created
- `user-updated`: When a user profile is updated
- `user-deleted`: When a user is deleted
- `user-rating-updated`: When a user's rating is updated

## Error Handling

The service provides comprehensive error handling with appropriate HTTP status codes:

- `400 Bad Request`: Invalid input or validation errors
- `404 Not Found`: User not found
- `409 Conflict`: Duplicate email or phone
- `500 Internal Server Error`: Unexpected errors

Error Response Format:
```json
{
  "timestamp": "2024-01-15T14:30:00",
  "status": 404,
  "error": "Not Found",
  "message": "User not found with id: 123",
  "path": "/api/users/123"
}
```

## Monitoring

The service exposes the following actuator endpoints:

- `/actuator/health`: Service health status
- `/actuator/info`: Service information
- `/actuator/metrics`: Application metrics
- `/actuator/prometheus`: Prometheus metrics

## Performance

### Connection Pooling

HikariCP configuration:
- Minimum idle connections: 5
- Maximum pool size: 20
- Connection timeout: 30 seconds
- Idle timeout: 5 minutes

### Database Optimizations

- Batch inserts and updates enabled
- Query result caching
- Connection provider autocommit disabled
- Proper indexing on frequently queried columns

## Security Considerations

- Input validation on all endpoints
- SQL injection prevention via JPA
- Unique constraints on email and phone
- Proper error messages without sensitive data exposure

## Development

### Adding New Features

1. Create entity in `model/` package
2. Create repository in `repository/` package
3. Implement business logic in `service/` package
4. Create DTOs in `dto/` package
5. Add REST endpoints in `controller/` package
6. Add tests in `src/test/`

### Code Style

- Use Lombok for boilerplate reduction
- Follow Spring Boot best practices
- Proper logging with SLF4J
- Comprehensive JavaDoc comments

## Testing

```bash
# Run all tests
mvn test

# Run specific test class
mvn test -Dtest=UserServiceTest

# Run with coverage
mvn clean test jacoco:report
```

## Deployment

### Docker

```dockerfile
# Dockerfile example
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY target/user-service-1.0.0.jar app.jar
EXPOSE 8082
ENTRYPOINT ["java", "-jar", "app.jar"]
```

```bash
# Build and run
docker build -t uber-user-service .
docker run -p 8082:8082 uber-user-service
```

### Kubernetes

```yaml
apiVersion: apps/v1
kind: Deployment
metadata:
  name: user-service
spec:
  replicas: 3
  selector:
    matchLabels:
      app: user-service
  template:
    metadata:
      labels:
        app: user-service
    spec:
      containers:
      - name: user-service
        image: uber-user-service:latest
        ports:
        - containerPort: 8082
        env:
        - name: SPRING_PROFILES_ACTIVE
          value: "prod"
```

## Troubleshooting

### Common Issues

1. **Database Connection Failed**
   - Check PostgreSQL is running
   - Verify credentials in application.yml
   - Check network connectivity

2. **Redis Connection Failed**
   - Ensure Redis server is running
   - Check Redis host and port configuration

3. **Eureka Registration Failed**
   - Verify Eureka server is running on port 8761
   - Check network connectivity to Eureka server

4. **Kafka Connection Issues**
   - Ensure Kafka and Zookeeper are running
   - Verify bootstrap servers configuration

## Contributing

1. Follow existing code style and patterns
2. Add unit tests for new features
3. Update documentation
4. Create pull request with detailed description

## License

Copyright (c) 2024 Uber Platform Team. All rights reserved.

## Support

For issues and questions:
- Create an issue in the repository
- Contact the platform team

## Version History

- **1.0.0** (2024-01-15): Initial release
  - User profile management
  - Search functionality
  - Redis caching
  - Kafka integration
  - Eureka service discovery
