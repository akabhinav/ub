# Admin Service

## Overview
The Admin Service is a comprehensive platform management system for the Uber-like application. It provides centralized administration, monitoring, analytics, and control over all aspects of the platform including users, drivers, trips, payments, and system health.

## Features

### 1. Dashboard & Monitoring
- Real-time system statistics
- Live metrics (active trips, online users, available drivers)
- Revenue tracking (daily, monthly, total)
- User and driver analytics by city
- System health monitoring

### 2. User Management
- View all users with detailed information
- Suspend/activate user accounts
- Track user activity and trip history
- View user statistics and spending patterns
- Search and filter users

### 3. Driver Management
- Review pending driver verifications
- Approve/reject driver applications
- View all drivers and their performance metrics
- Monitor driver ratings and earnings
- Track driver compliance and documentation

### 4. Trip Management
- View all trips with detailed analytics
- Monitor active trips in real-time
- Resolve trip disputes
- Track trip patterns and routes
- Search trips by various criteria

### 5. Analytics & Reporting
- Revenue analytics by city, payment method, and time period
- Popular routes analysis
- Driver performance metrics
- Peak hours identification
- Custom date range reports

### 6. Audit & Compliance
- Comprehensive audit logging of all admin actions
- Track changes with timestamps and IP addresses
- View audit history by admin or date range
- Failed action tracking
- Compliance reporting

### 7. Advanced Search
- Elasticsearch integration for fast searching
- Search trips by user, driver, location
- Advanced filtering capabilities
- Real-time indexing

## Technology Stack

- **Framework**: Spring Boot 3.1.5
- **Language**: Java 17
- **Databases**:
  - PostgreSQL (Admin users)
  - MongoDB (Audit logs)
  - Redis (Caching)
  - Elasticsearch (Search & Analytics)
- **Service Discovery**: Eureka Client
- **API Communication**: WebClient (Reactive)
- **Security**: Spring Security with Role-Based Access Control
- **Monitoring**: Spring Boot Actuator + Prometheus

## Architecture

### Service Clients
The Admin Service communicates with other microservices via Eureka-enabled WebClient:
- User Service Client
- Driver Service Client
- Trip Service Client
- Payment Service Client
- Rating Service Client

### Database Schema

#### PostgreSQL (admin_users)
- Admin users with roles and permissions
- Role-based access control (SUPER_ADMIN, ADMIN, SUPPORT, ANALYST, MODERATOR)

#### MongoDB (audit_logs)
- Comprehensive audit trail
- Admin action logging
- System event tracking

#### Elasticsearch (trips)
- Fast search and analytics
- Trip data indexing
- Advanced querying

## API Endpoints

### Dashboard
- `GET /api/admin/dashboard` - Get system statistics
- `GET /api/admin/dashboard/realtime` - Get real-time metrics
- `GET /api/admin/dashboard/revenue` - Get revenue statistics

### User Management
- `GET /api/admin/users` - Get all users
- `GET /api/admin/users/{id}` - Get user details
- `PUT /api/admin/users/{id}/suspend` - Suspend user
- `PUT /api/admin/users/{id}/activate` - Activate user

### Driver Management
- `GET /api/admin/drivers` - Get all drivers
- `GET /api/admin/drivers/pending` - Get pending verifications
- `PUT /api/admin/drivers/{id}/verify` - Approve/reject driver

### Trip Management
- `GET /api/admin/trips` - Get all trips
- `GET /api/admin/trips/{id}` - Get trip details
- `PUT /api/admin/trips/{id}/dispute/resolve` - Resolve dispute

### Analytics
- `GET /api/admin/analytics/revenue-by-city` - Revenue by city
- `GET /api/admin/analytics/popular-routes` - Popular routes
- `GET /api/admin/analytics/driver-performance` - Driver performance
- `GET /api/admin/analytics/peak-hours` - Peak hours analysis

### Audit & System
- `GET /api/admin/audit-logs` - Get audit logs (paginated)
- `GET /api/admin/audit-logs/admin/{adminId}` - Get logs by admin
- `GET /api/admin/system/health` - Get system health

## Security

### Role-Based Access Control (RBAC)
- **SUPER_ADMIN**: Full system access
- **ADMIN**: Administrative operations
- **SUPPORT**: User and driver support operations
- **ANALYST**: Read-only analytics access
- **MODERATOR**: Content moderation and user management

### Audit Logging
All admin actions are automatically logged with:
- Admin user ID and username
- Action type and resource
- Changes made
- IP address
- Timestamp
- Success/failure status

## Configuration

### Required Environment Variables
```yaml
# PostgreSQL
POSTGRES_URL=jdbc:postgresql://localhost:5432/uber_admin
POSTGRES_USER=postgres
POSTGRES_PASSWORD=postgres

# MongoDB
MONGODB_HOST=localhost
MONGODB_PORT=27017
MONGODB_DATABASE=uber_admin_logs

# Redis
REDIS_HOST=localhost
REDIS_PORT=6379

# Elasticsearch
ELASTICSEARCH_URL=http://localhost:9200

# Eureka
EUREKA_URL=http://localhost:8761/eureka/
```

### Port Configuration
- Service Port: 8091
- Actuator: /actuator

## Running the Service

### Prerequisites
1. PostgreSQL database `uber_admin` created
2. MongoDB running
3. Redis running
4. Elasticsearch running
5. Eureka server running
6. Other microservices (user, driver, trip, payment, rating) running

### Build
```bash
cd admin-service
mvn clean install
```

### Run
```bash
mvn spring-boot:run
```

Or with custom configuration:
```bash
java -jar target/admin-service-1.0.0.jar --spring.profiles.active=prod
```

## Monitoring & Health Checks

### Actuator Endpoints
- Health: `http://localhost:8091/actuator/health`
- Metrics: `http://localhost:8091/actuator/metrics`
- Prometheus: `http://localhost:8091/actuator/prometheus`

### System Health Check
The service provides comprehensive health checks for:
- All dependent microservices
- PostgreSQL database
- MongoDB
- Redis cache
- Elasticsearch

## Caching Strategy

Redis caching is implemented for:
- Dashboard statistics (TTL: 5 minutes)
- System health data (TTL: 1 minute)
- Analytics reports (TTL: 10 minutes)

## Future Enhancements

1. Real-time notifications for system alerts
2. Advanced machine learning-based fraud detection
3. Automated reporting and scheduled exports
4. Integration with external BI tools
5. Mobile app for on-the-go administration
6. Multi-language support
7. Advanced permission management
8. Data export capabilities (CSV, Excel, PDF)

## License
Proprietary - Uber Platform

## Contact
Admin Service Team
