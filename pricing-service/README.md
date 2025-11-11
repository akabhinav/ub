# Pricing Service

A comprehensive pricing service for the Uber platform with dynamic surge pricing algorithm based on real-time demand and supply.

## Features

- **Dynamic Fare Calculation**: Calculate fares based on distance, duration, vehicle type, and location
- **Surge Pricing Algorithm**: Real-time surge pricing based on demand/supply ratio
  - 1.0x = Balanced (supply meets demand)
  - 1.5x = High demand
  - 2.0x+ = Very high demand
- **Multi-City Support**: Support for multiple cities with different pricing rules
- **Multiple Vehicle Types**: Different pricing for various vehicle types (Sedan, SUV, Premium, etc.)
- **Redis Caching**: Fast pricing rule lookups and surge data caching
- **Promo Code Support**: Apply promotional codes for discounts
- **Geospatial Queries**: Location-based surge pricing using PostGIS

## Architecture

- **Spring Boot 3.2.0**: Modern Java framework
- **PostgreSQL with PostGIS**: Geospatial database for location-based queries
- **Redis**: Caching layer for pricing rules and surge data
- **Eureka Client**: Service discovery integration
- **Hibernate Spatial**: JPA support for geospatial data types

## API Endpoints

### Fare Estimation

#### POST /api/pricing/estimate
Get fare estimate with full details
```json
{
  "pickupLatitude": 37.7749,
  "pickupLongitude": -122.4194,
  "dropoffLatitude": 37.8049,
  "dropoffLongitude": -122.4094,
  "vehicleType": "SEDAN",
  "cityCode": "SF",
  "distanceKm": 5.2,
  "durationMinutes": 15,
  "promoCode": "FIRST10",
  "includeSurge": true
}
```

#### POST /api/pricing/calculate
Calculate fare with query parameters
```
POST /api/pricing/calculate?distance=5.2&duration=15&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF&promoCode=FIRST10
```

### Surge Pricing

#### GET /api/pricing/surge
Get surge pricing information for a location
```
GET /api/pricing/surge?latitude=37.7749&longitude=-122.4194
```

### Pricing Rules

#### GET /api/pricing/rules
Get all active pricing rules
```
GET /api/pricing/rules?cityCode=SF&vehicleType=SEDAN
```

#### POST /api/pricing/rules
Create new pricing rule
```json
{
  "vehicleType": "SEDAN",
  "basePrice": 5.00,
  "pricePerKm": 1.50,
  "pricePerMinute": 0.30,
  "minimumFare": 8.00,
  "bookingFee": 2.00,
  "validFrom": "2024-01-01T00:00:00",
  "validTo": "2024-12-31T23:59:59",
  "cityCode": "SF",
  "active": true
}
```

#### PUT /api/pricing/rules/{id}
Update existing pricing rule

#### DELETE /api/pricing/rules/{id}
Deactivate pricing rule

#### GET /api/pricing/vehicle-types
Get available vehicle types for a city
```
GET /api/pricing/vehicle-types?cityCode=SF
```

## Surge Pricing Algorithm

The surge pricing algorithm calculates dynamic multipliers based on the demand/supply ratio:

```
Demand/Supply Ratio = Active Rides / Active Drivers
```

### Surge Levels

| Ratio | Multiplier | Demand Level |
|-------|-----------|--------------|
| < 1.0 | 1.0x | LOW |
| 1.0 - 1.3 | 1.2x | MEDIUM |
| 1.3 - 1.8 | 1.5x | HIGH |
| 1.8 - 2.5 | 2.0x | VERY_HIGH |
| > 2.5 | Dynamic (up to 5.0x) | VERY_HIGH |

### Surge Calculation Features

- **Real-time Updates**: Surge data updates every 5 minutes
- **Automatic Expiration**: Surge data expires after 5 minutes
- **Location-based**: Different surge multipliers for different areas
- **Geofencing**: Uses PostGIS polygons for area boundaries

## Database Schema

### pricing_rules
Stores pricing configurations for different vehicle types and cities.

```sql
- id (Primary Key)
- vehicle_type (VARCHAR)
- base_price (DECIMAL)
- price_per_km (DECIMAL)
- price_per_minute (DECIMAL)
- minimum_fare (DECIMAL)
- booking_fee (DECIMAL)
- valid_from (TIMESTAMP)
- valid_to (TIMESTAMP)
- city_code (VARCHAR)
- active (BOOLEAN)
```

### surge_pricing
Stores real-time surge pricing data for geographic areas.

```sql
- id (Primary Key)
- area (GEOMETRY - Polygon)
- current_multiplier (DECIMAL)
- demand_level (VARCHAR)
- active_drivers (INTEGER)
- active_rides (INTEGER)
- calculated_at (TIMESTAMP)
- city_code (VARCHAR)
- area_name (VARCHAR)
- expires_at (TIMESTAMP)
- active (BOOLEAN)
```

## Configuration

### Database Setup

1. Install PostgreSQL with PostGIS extension:
```sql
CREATE DATABASE uber_pricing;
\c uber_pricing;
CREATE EXTENSION postgis;
```

2. Update `application.yml` with database credentials

### Redis Setup

1. Install and start Redis:
```bash
redis-server
```

2. Update Redis configuration in `application.yml`

### Environment Variables

For production deployment:
- `DB_HOST`: PostgreSQL host
- `DB_PORT`: PostgreSQL port
- `DB_NAME`: Database name
- `DB_USERNAME`: Database username
- `DB_PASSWORD`: Database password
- `REDIS_HOST`: Redis host
- `REDIS_PORT`: Redis port
- `REDIS_PASSWORD`: Redis password
- `EUREKA_URI`: Eureka server URL

## Running the Service

### Development Mode
```bash
mvn spring-boot:run -Dspring-boot.run.profiles=dev
```

### Production Mode
```bash
mvn clean package
java -jar -Dspring.profiles.active=prod target/pricing-service-1.0.0.jar
```

## Testing

### Sample Pricing Rules

```sql
INSERT INTO pricing_rules (vehicle_type, base_price, price_per_km, price_per_minute, minimum_fare, booking_fee, valid_from, valid_to, city_code, active, created_at, updated_at)
VALUES
('SEDAN', 5.00, 1.50, 0.30, 8.00, 2.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'SF', true, NOW(), NOW()),
('SUV', 8.00, 2.00, 0.40, 12.00, 3.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'SF', true, NOW(), NOW()),
('PREMIUM', 10.00, 2.50, 0.50, 15.00, 5.00, '2024-01-01 00:00:00', '2024-12-31 23:59:59', 'SF', true, NOW(), NOW());
```

### Sample Surge Pricing

```sql
INSERT INTO surge_pricing (area, current_multiplier, demand_level, active_drivers, active_rides, calculated_at, city_code, area_name, expires_at, active, created_at, updated_at)
VALUES
(ST_GeomFromText('POLYGON((-122.45 37.75, -122.40 37.75, -122.40 37.80, -122.45 37.80, -122.45 37.75))', 4326),
 1.5, 'HIGH', 10, 18, NOW(), 'SF', 'Downtown', NOW() + INTERVAL '5 minutes', true, NOW(), NOW());
```

## Caching Strategy

- **Pricing Rules**: Cached for 1 hour
- **Surge Data**: Cached for 5 minutes
- **Cache Keys**:
  - `pricing:pricingRules:{vehicleType}_{cityCode}`
  - `pricing:surge:{latitude}_{longitude}`

## Monitoring

- **Health Check**: `GET /api/pricing/health`
- **Actuator**: `http://localhost:8087/actuator`
- **Metrics**: `http://localhost:8087/actuator/metrics`
- **Prometheus**: `http://localhost:8087/actuator/prometheus`

## Service Port

- **Default Port**: 8087

## Dependencies

- Spring Boot Web
- Spring Data JPA
- PostgreSQL Driver
- Hibernate Spatial
- Spring Cloud Eureka Client
- Spring Data Redis
- Spring Cache
- Lombok
- Common Module

## Future Enhancements

1. **ML-based Surge Prediction**: Predict surge pricing based on historical data
2. **Time-based Pricing**: Peak hour pricing
3. **Weather-based Pricing**: Adjust pricing based on weather conditions
4. **Event-based Surge**: Automatic surge during events (concerts, sports, etc.)
5. **Customer Segmentation**: Different pricing for different customer tiers
6. **Real-time Notifications**: Push notifications for surge pricing changes

## License

Copyright © 2024 Uber Technologies Inc.
