# Trip Service

Trip Service is responsible for managing the complete lifecycle of rides in the Uber platform, from creation to completion or cancellation.

## Features

- **Complete Trip Lifecycle Management**: Handles all stages of a trip from request to completion
- **State Machine Implementation**: Enforces valid state transitions with proper validation
- **Event-Driven Architecture**: Publishes Kafka events for all trip state changes
- **Pessimistic Locking**: Ensures data consistency during concurrent updates
- **Real-time Tracking**: Supports location updates during trip progress
- **Comprehensive History**: Maintains complete trip history with statistics

## Technology Stack

- Spring Boot 3.2.0
- Spring Data JPA
- PostgreSQL (uber_trips database)
- Redis (Caching)
- Apache Kafka (Event streaming)
- Eureka Client (Service discovery)
- Lombok

## Trip States

The service implements a state machine with the following states:

1. **REQUESTED** - Initial state when trip is created
2. **SEARCHING_DRIVER** - Looking for available driver
3. **DRIVER_ASSIGNED** - Driver has accepted the trip
4. **DRIVER_ARRIVED** - Driver reached pickup location
5. **PICKUP_CONFIRMED** - Rider confirmed pickup
6. **IN_PROGRESS** - Trip is in progress
7. **COMPLETED** - Trip completed successfully
8. **CANCELLED_BY_RIDER** - Trip cancelled by rider
9. **CANCELLED_BY_DRIVER** - Trip cancelled by driver
10. **CANCELLED_BY_SYSTEM** - Trip cancelled by system
11. **NO_DRIVER_AVAILABLE** - No driver found
12. **PAYMENT_PENDING** - Payment processing
13. **PAYMENT_FAILED** - Payment failed

## API Endpoints

### Create Trip
```
POST /api/trips
Body: CreateTripRequest
Response: TripResponse
```

### Accept Trip
```
PUT /api/trips/{id}/accept?driverId={driverId}
Response: TripResponse
```

### Driver Arrived
```
PUT /api/trips/{id}/arrive
Body: TripLocation (optional)
Response: TripResponse
```

### Start Trip
```
PUT /api/trips/{id}/start
Body: TripLocation (optional)
Response: TripResponse
```

### Complete Trip
```
PUT /api/trips/{id}/complete
Body: TripStatusUpdate
Response: TripResponse
```

### Cancel Trip
```
PUT /api/trips/{id}/cancel
Body: TripStatusUpdate
Response: TripResponse
```

### Get Trip
```
GET /api/trips/{id}
Response: TripResponse
```

### Get Rider Trip History
```
GET /api/trips/rider/{riderId}
Response: TripHistoryResponse
```

### Get Driver Trip History
```
GET /api/trips/driver/{driverId}
Response: TripHistoryResponse
```

### Get Active Trips
```
GET /api/trips/active?riderId={riderId}&driverId={driverId}
Response: List<TripResponse>
```

### Update Trip Location
```
PUT /api/trips/{id}/location
Body: TripLocation
Response: 200 OK
```

## Event Publishing

The service publishes the following events to Kafka topic `trip-events`:

- **TRIP_CREATED** - When a new trip is created
- **TRIP_ACCEPTED** - When driver accepts the trip
- **DRIVER_ARRIVED** - When driver reaches pickup location
- **TRIP_STARTED** - When trip starts
- **TRIP_COMPLETED** - When trip completes
- **TRIP_CANCELLED** - When trip is cancelled

## Database Schema

### trips table
- id (Primary Key)
- rider_id
- driver_id
- ride_request_id (Unique)
- pickup_latitude, pickup_longitude, pickup_address
- dropoff_latitude, dropoff_longitude, dropoff_address
- actual_pickup_latitude, actual_pickup_longitude, actual_pickup_address
- actual_dropoff_latitude, actual_dropoff_longitude, actual_dropoff_address
- status
- vehicle_type
- requested_at, accepted_at, arrived_at, started_at, completed_at, cancelled_at
- cancellation_reason, cancelled_by
- estimated_fare, actual_fare
- distance, duration
- route (JSONB)
- created_at, updated_at
- version (for optimistic locking)

## Configuration

The service runs on port **8086** and connects to:
- PostgreSQL: `localhost:5432/uber_trips`
- Redis: `localhost:6379`
- Kafka: `localhost:9092`
- Eureka: `localhost:8761`

## Running the Service

1. Ensure PostgreSQL, Redis, Kafka, and Eureka are running
2. Build the project: `mvn clean install`
3. Run the service: `mvn spring-boot:run`

## Dependencies

This service depends on the `common` module for shared enums (RideStatus, VehicleType) and utilities.
