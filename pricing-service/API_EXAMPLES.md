# Pricing Service API Examples

Collection of curl commands to test the Pricing Service API endpoints.

## Base URL
```
http://localhost:8087
```

## 1. Health Check

### Check Service Health
```bash
curl -X GET http://localhost:8087/api/pricing/health
```

## 2. Fare Estimation

### Get Fare Estimate (POST with JSON)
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
    "durationMinutes": 15,
    "promoCode": "FIRST10",
    "includeSurge": true
  }'
```

### Calculate Fare (POST with Query Parameters)
```bash
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.2&duration=15&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF&promoCode=FIRST10"
```

### Calculate Fare without Promo Code
```bash
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=10.5&duration=25&vehicleType=SUV&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"
```

### Calculate Premium Fare
```bash
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=15.0&duration=30&vehicleType=PREMIUM&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"
```

## 3. Surge Pricing

### Get Surge Info for Location
```bash
curl -X GET "http://localhost:8087/api/pricing/surge?latitude=37.7749&longitude=-122.4194"
```

### Get Surge Info for Downtown SF
```bash
curl -X GET "http://localhost:8087/api/pricing/surge?latitude=37.7850&longitude=-122.4050"
```

### Get Surge Info for Airport Area
```bash
curl -X GET "http://localhost:8087/api/pricing/surge?latitude=37.6150&longitude=-122.3750"
```

## 4. Pricing Rules

### Get All Pricing Rules
```bash
curl -X GET http://localhost:8087/api/pricing/rules
```

### Get Pricing Rules for a City
```bash
curl -X GET "http://localhost:8087/api/pricing/rules?cityCode=SF"
```

### Get Pricing Rules for Specific Vehicle Type and City
```bash
curl -X GET "http://localhost:8087/api/pricing/rules?cityCode=SF&vehicleType=SEDAN"
```

### Get Specific Pricing Rule by ID
```bash
curl -X GET http://localhost:8087/api/pricing/rules/1
```

### Create New Pricing Rule
```bash
curl -X POST http://localhost:8087/api/pricing/rules \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleType": "XL",
    "basePrice": 7.00,
    "pricePerKm": 1.80,
    "pricePerMinute": 0.35,
    "minimumFare": 10.00,
    "bookingFee": 2.50,
    "validFrom": "2024-01-01T00:00:00",
    "validTo": "2024-12-31T23:59:59",
    "cityCode": "SF",
    "active": true
  }'
```

### Update Pricing Rule
```bash
curl -X PUT http://localhost:8087/api/pricing/rules/1 \
  -H "Content-Type: application/json" \
  -d '{
    "vehicleType": "SEDAN",
    "basePrice": 5.50,
    "pricePerKm": 1.60,
    "pricePerMinute": 0.32,
    "minimumFare": 8.50,
    "bookingFee": 2.20,
    "validFrom": "2024-01-01T00:00:00",
    "validTo": "2024-12-31T23:59:59",
    "cityCode": "SF",
    "active": true
  }'
```

### Deactivate Pricing Rule
```bash
curl -X DELETE http://localhost:8087/api/pricing/rules/1
```

## 5. Vehicle Types

### Get Available Vehicle Types for a City
```bash
curl -X GET "http://localhost:8087/api/pricing/vehicle-types?cityCode=SF"
```

## 6. Admin - Surge Management

### Manually Update Surge Pricing
```bash
curl -X POST http://localhost:8087/api/pricing/admin/surge/update \
  -H "Content-Type: application/json" \
  -d '{
    "areaName": "Downtown",
    "cityCode": "SF",
    "activeDrivers": 15,
    "activeRides": 30
  }'
```

### Create New Surge Area
```bash
curl -X POST http://localhost:8087/api/pricing/admin/surge/create \
  -H "Content-Type: application/json" \
  -d '{
    "areaName": "Tech District",
    "cityCode": "SF",
    "activeDrivers": 20,
    "activeRides": 25,
    "coordinates": [-122.45, 37.75, -122.40, 37.80]
  }'
```

### Get All Surge Data
```bash
curl -X GET http://localhost:8087/api/pricing/admin/surge/all
```

### Get Active Surge Data for City
```bash
curl -X GET "http://localhost:8087/api/pricing/admin/surge/all?cityCode=SF&activeOnly=true"
```

### Get Specific Surge by ID
```bash
curl -X GET http://localhost:8087/api/pricing/admin/surge/1
```

### Deactivate Surge Pricing
```bash
curl -X DELETE http://localhost:8087/api/pricing/admin/surge/1
```

### Trigger Surge Update for All Areas
```bash
curl -X POST http://localhost:8087/api/pricing/admin/surge/trigger-update
```

### Get Surge Statistics
```bash
curl -X GET http://localhost:8087/api/pricing/admin/surge/stats
```

### Get Surge Statistics for Specific City
```bash
curl -X GET "http://localhost:8087/api/pricing/admin/surge/stats?cityCode=SF"
```

## 7. Test Scenarios

### Scenario 1: Normal Fare Calculation (No Surge)
```bash
# 1. Check surge status (should be low or no surge)
curl -X GET "http://localhost:8087/api/pricing/surge?latitude=37.7500&longitude=-122.4500"

# 2. Calculate fare
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=8.0&duration=20&vehicleType=SEDAN&pickupLat=37.7500&pickupLon=-122.4500&cityCode=SF"
```

### Scenario 2: High Demand Surge Pricing
```bash
# 1. Set high surge (more rides than drivers)
curl -X POST http://localhost:8087/api/pricing/admin/surge/update \
  -H "Content-Type: application/json" \
  -d '{
    "areaName": "Downtown",
    "cityCode": "SF",
    "activeDrivers": 10,
    "activeRides": 25
  }'

# 2. Check surge status
curl -X GET "http://localhost:8087/api/pricing/surge?latitude=37.7850&longitude=-122.4050"

# 3. Calculate fare with surge
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=8.0&duration=20&vehicleType=SEDAN&pickupLat=37.7850&pickupLon=-122.4050&cityCode=SF"
```

### Scenario 3: Promo Code Application
```bash
# Test different promo codes
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=10.0&duration=25&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF&promoCode=FIRST10"

curl -X POST "http://localhost:8087/api/pricing/calculate?distance=10.0&duration=25&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF&promoCode=SAVE20"

curl -X POST "http://localhost:8087/api/pricing/calculate?distance=10.0&duration=25&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF&promoCode=FLAT50"
```

### Scenario 4: Different Vehicle Types
```bash
# SEDAN
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"

# SUV
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=SUV&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"

# PREMIUM
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=PREMIUM&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"

# BIKE
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=BIKE&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"
```

### Scenario 5: Multiple Cities
```bash
# San Francisco
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=SEDAN&pickupLat=37.7749&pickupLon=-122.4194&cityCode=SF"

# New York
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=SEDAN&pickupLat=40.7128&pickupLon=-74.0060&cityCode=NY"

# Los Angeles
curl -X POST "http://localhost:8087/api/pricing/calculate?distance=5.0&duration=15&vehicleType=SEDAN&pickupLat=34.0522&pickupLon=-118.2437&cityCode=LA"
```

## 8. Monitoring Endpoints

### Actuator Health
```bash
curl -X GET http://localhost:8087/actuator/health
```

### Actuator Metrics
```bash
curl -X GET http://localhost:8087/actuator/metrics
```

### Prometheus Metrics
```bash
curl -X GET http://localhost:8087/actuator/prometheus
```

## Response Examples

### Successful Fare Estimate Response
```json
{
  "estimateId": "123e4567-e89b-12d3-a456-426614174000",
  "vehicleType": "SEDAN",
  "cityCode": "SF",
  "priceBreakdown": {
    "basePrice": 5.00,
    "distanceCharge": 7.80,
    "timeCharge": 4.50,
    "bookingFee": 2.00,
    "surgeCharge": 2.90,
    "subtotal": 22.20,
    "discount": 2.22,
    "totalFare": 19.98,
    "minimumFare": 8.00,
    "currency": "USD",
    "distanceKm": 5.2,
    "durationMinutes": 15
  },
  "surgeInfo": {
    "multiplier": 1.50,
    "demandLevel": "HIGH",
    "areaName": "Downtown",
    "cityCode": "SF",
    "activeDrivers": 15,
    "activeRides": 25,
    "demandSupplyRatio": 1.67,
    "isSurgeActive": true,
    "message": "Prices are higher due to high demand (1.5x)"
  },
  "estimatedAt": "2024-01-15T10:30:00",
  "validUntil": "2024-01-15T10:35:00",
  "promoCodeApplied": "FIRST10",
  "surgeApplied": true,
  "message": "Fare estimate calculated successfully"
}
```

### Surge Info Response
```json
{
  "multiplier": 1.50,
  "demandLevel": "HIGH",
  "areaName": "Downtown",
  "cityCode": "SF",
  "activeDrivers": 15,
  "activeRides": 25,
  "demandSupplyRatio": 1.67,
  "calculatedAt": "2024-01-15T10:25:00",
  "expiresAt": "2024-01-15T10:30:00",
  "isSurgeActive": true,
  "message": "Prices are higher due to high demand (1.5x)"
}
```
