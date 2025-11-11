# User Service - Project Structure

## Complete File Listing

```
user-service/
├── pom.xml                                 # Maven build configuration with all dependencies
├── Dockerfile                              # Multi-stage Docker build configuration
├── docker-compose.yml                      # Complete stack orchestration
├── start.sh                                # Startup script for local development
├── .gitignore                              # Git ignore patterns
├── README.md                               # Comprehensive documentation
├── PROJECT_STRUCTURE.md                    # This file
│
├── src/
│   ├── main/
│   │   ├── java/com/uber/user/
│   │   │   ├── UserServiceApplication.java           # Main Spring Boot application
│   │   │   │
│   │   │   ├── config/                               # Configuration classes
│   │   │   │   ├── KafkaConfig.java                  # Kafka topics configuration
│   │   │   │   └── RedisConfig.java                  # Redis cache configuration
│   │   │   │
│   │   │   ├── controller/                           # REST API Controllers
│   │   │   │   └── UserController.java               # User management endpoints
│   │   │   │
│   │   │   ├── dto/                                  # Data Transfer Objects
│   │   │   │   ├── UpdateProfileRequest.java         # Profile update request DTO
│   │   │   │   └── UserProfileDTO.java               # User profile response DTO
│   │   │   │
│   │   │   ├── exception/                            # Exception handling
│   │   │   │   ├── DuplicateUserException.java       # Duplicate user exception
│   │   │   │   ├── GlobalExceptionHandler.java       # Global exception handler
│   │   │   │   └── UserNotFoundException.java        # User not found exception
│   │   │   │
│   │   │   ├── model/                                # JPA Entities
│   │   │   │   ├── Address.java                      # Embeddable address entity
│   │   │   │   └── User.java                         # User entity with all fields
│   │   │   │
│   │   │   ├── repository/                           # Data Access Layer
│   │   │   │   └── UserRepository.java               # User repository with custom queries
│   │   │   │
│   │   │   └── service/                              # Business Logic Layer
│   │   │       └── UserService.java                  # User service with caching
│   │   │
│   │   └── resources/
│   │       ├── application.yml                       # Main application configuration
│   │       ├── application-dev.yml                   # Development environment config
│   │       ├── application-prod.yml                  # Production environment config
│   │       └── db/
│   │           └── init.sql                          # Database initialization script
│   │
│   └── test/
│       └── java/com/uber/user/
│           └── service/
│               └── UserServiceTest.java              # Comprehensive unit tests
```

## File Descriptions

### Core Application Files

1. **pom.xml**
   - Maven project configuration
   - Dependencies: Spring Boot Web, JPA, PostgreSQL, Eureka Client, Redis, Kafka, Lombok
   - Java 21 configuration with preview features
   - Build plugins and compiler settings

2. **UserServiceApplication.java**
   - Main Spring Boot application class
   - Enables: Service Discovery, JPA Auditing, Caching, Kafka

### Configuration (config/)

3. **RedisConfig.java**
   - Redis cache configuration
   - Custom ObjectMapper with Java 8 date/time support
   - Multiple cache regions with different TTLs
   - Connection pooling via Lettuce

4. **KafkaConfig.java**
   - Kafka topics configuration
   - Topics: user-created, user-updated, user-deleted, user-rating-updated
   - Partitions and replication settings

### Controllers (controller/)

5. **UserController.java**
   - REST API endpoints
   - GET /api/users/{id} - Get user by ID
   - PUT /api/users/{id} - Update user profile
   - GET /api/users/profile - Get profile by email/phone
   - GET /api/users/search - Search users
   - GET /api/users - Get all users
   - GET /api/users/top-rated - Get top-rated users
   - POST /api/users/{id}/rides/increment - Increment rides
   - PUT /api/users/{id}/rating - Update rating

### DTOs (dto/)

6. **UserProfileDTO.java**
   - User profile response DTO
   - JSON serialization configuration
   - Conversion methods to/from entity

7. **UpdateProfileRequest.java**
   - Profile update request DTO
   - Validation constraints
   - Partial update support

### Exceptions (exception/)

8. **UserNotFoundException.java**
   - Custom exception for user not found scenarios
   - Multiple constructors for different use cases

9. **DuplicateUserException.java**
   - Custom exception for duplicate email/phone
   - Field-specific error messages

10. **GlobalExceptionHandler.java**
    - Centralized exception handling
    - Consistent error response format
    - Handles validation, not found, conflict, and general errors

### Models (model/)

11. **User.java**
    - Main user entity
    - Fields: id, email, phone, fullName, profilePicture, dateOfBirth, address
    - Additional: preferredLanguage, preferredPaymentMethod, rating, totalRides
    - JPA annotations and validation
    - Auditing: createdAt, updatedAt
    - Business methods: incrementTotalRides(), updateRating()

12. **Address.java**
    - Embeddable address entity
    - Fields: street, city, state, country, postalCode
    - Validation constraints

### Repository (repository/)

13. **UserRepository.java**
    - JPA repository interface
    - Custom query methods
    - findByEmail, findByPhone
    - searchUsers, findByCity, findTopRatedUsers

### Service (service/)

14. **UserService.java**
    - Business logic layer
    - Methods: getUserById, updateProfile, getProfileByUserId, searchUsers
    - Redis caching with @Cacheable and @CacheEvict
    - Transaction management
    - Error handling and validation

### Resources (resources/)

15. **application.yml**
    - Main configuration file
    - Server port: 8082
    - PostgreSQL connection (uber_users database)
    - HikariCP connection pool settings
    - Redis configuration
    - Kafka configuration
    - Eureka service discovery
    - Actuator endpoints
    - Logging configuration

16. **application-dev.yml**
    - Development environment overrides
    - Enhanced logging
    - ddl-auto: create-drop
    - All actuator endpoints exposed

17. **application-prod.yml**
    - Production environment overrides
    - Minimal logging
    - ddl-auto: validate
    - Environment variable support
    - Restricted actuator endpoints

18. **init.sql**
    - Database initialization script
    - Table creation with indexes
    - Sample data for testing
    - Triggers for updated_at

### Testing (test/)

19. **UserServiceTest.java**
    - Comprehensive unit tests
    - Tests for all service methods
    - Success and failure scenarios
    - Mockito for repository mocking
    - 20+ test cases

### Docker & Deployment

20. **Dockerfile**
    - Multi-stage build
    - Stage 1: Maven build
    - Stage 2: Runtime with JRE
    - Non-root user configuration
    - Health check included
    - JVM optimization

21. **docker-compose.yml**
    - Complete stack orchestration
    - Services: PostgreSQL, Redis, Kafka, Zookeeper, Eureka, User Service
    - Network configuration
    - Volume persistence
    - Health checks for all services

### Scripts & Documentation

22. **start.sh**
    - Startup script for local development
    - Pre-flight checks (Java version, PostgreSQL, Redis)
    - Profile selection
    - Automatic build if needed
    - JVM configuration

23. **README.md**
    - Comprehensive documentation
    - Architecture overview
    - Setup instructions
    - API documentation with examples
    - Configuration guide
    - Troubleshooting section

24. **.gitignore**
    - Maven artifacts
    - IDE files (IntelliJ, Eclipse, VS Code)
    - Log files
    - Environment files
    - OS-specific files

## Key Features

### Java 21 Features
- Records (in DTOs if needed)
- Pattern matching
- Text blocks in SQL queries
- Virtual threads support (with configuration)
- Preview features enabled

### Spring Boot 3.2.1 Features
- Native compilation ready
- AOT processing support
- Improved observability
- Jakarta EE 10
- Spring Cloud 2023.0.0

### Production-Ready Features
- Connection pooling (HikariCP)
- Redis caching
- Kafka messaging
- Service discovery (Eureka)
- Health checks
- Metrics (Prometheus)
- Comprehensive logging
- Error handling
- Input validation
- Transaction management
- Audit trails (JPA Auditing)

### Performance Optimizations
- Database indexes on frequently queried columns
- Redis caching with configurable TTL
- Connection pooling with optimal settings
- Batch operations for inserts/updates
- Query optimization with proper fetch strategies

### Security Features
- Input validation on all endpoints
- SQL injection prevention via JPA
- Unique constraints on email and phone
- Error messages without sensitive data
- Non-root Docker user

## Build & Run

```bash
# Local development
./start.sh dev

# Production
./start.sh prod

# Docker
docker-compose up -d

# Maven
mvn clean package
java -jar target/user-service-1.0.0.jar
```

## Testing

```bash
# Run all tests
mvn test

# Run with coverage
mvn clean test jacoco:report
```

## Monitoring

- Health: http://localhost:8082/actuator/health
- Metrics: http://localhost:8082/actuator/metrics
- Prometheus: http://localhost:8082/actuator/prometheus

## Next Steps

1. Add integration tests
2. Add API documentation (Swagger/OpenAPI)
3. Add security (Spring Security, OAuth2)
4. Add rate limiting
5. Add pagination for list endpoints
6. Add GraphQL support (optional)
7. Add WebSocket support (optional)
8. Add distributed tracing (Zipkin/Jaeger)
