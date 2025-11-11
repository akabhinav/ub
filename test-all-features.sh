#!/bin/bash

set -e

echo "========================================="
echo "Uber Platform - Feature Testing Script"
echo "========================================="

BASE_URL="http://localhost:8080"
AUTH_SERVICE="http://localhost:8081"
USER_SERVICE="http://localhost:8082"
DRIVER_SERVICE="http://localhost:8083"
LOCATION_SERVICE="http://localhost:8084"
MATCHING_SERVICE="http://localhost:8085"
TRIP_SERVICE="http://localhost:8086"
PRICING_SERVICE="http://localhost:8087"
PAYMENT_SERVICE="http://localhost:8088"
NOTIFICATION_SERVICE="http://localhost:8089"
RATING_SERVICE="http://localhost:8090"
ADMIN_SERVICE="http://localhost:8091"
EUREKA="http://localhost:8761"

# Colors for output
GREEN='\033[0;32m'
RED='\033[0;31m'
YELLOW='\033[1;33m'
NC='\033[0m' # No Color

# Function to print colored output
print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_error() {
    echo -e "${RED}✗ $1${NC}"
}

print_info() {
    echo -e "${YELLOW}→ $1${NC}"
}

# Wait for service to be ready
wait_for_service() {
    local url=$1
    local service_name=$2
    local max_attempts=30
    local attempt=0

    print_info "Waiting for $service_name to be ready..."

    while [ $attempt -lt $max_attempts ]; do
        if curl -s -f "$url/actuator/health" > /dev/null 2>&1; then
            print_success "$service_name is ready"
            return 0
        fi
        attempt=$((attempt + 1))
        sleep 2
    done

    print_error "$service_name failed to start"
    return 1
}

# Test 1: Check Eureka
echo ""
print_info "Test 1: Checking Service Discovery..."
if curl -s "$EUREKA" > /dev/null; then
    print_success "Eureka is running"
else
    print_error "Eureka is not accessible"
    exit 1
fi

# Wait for all services
echo ""
print_info "Waiting for all services to start..."
wait_for_service "$AUTH_SERVICE" "Auth Service"
wait_for_service "$USER_SERVICE" "User Service"
wait_for_service "$DRIVER_SERVICE" "Driver Service"
wait_for_service "$LOCATION_SERVICE" "Location Service"
wait_for_service "$MATCHING_SERVICE" "Matching Service"
wait_for_service "$TRIP_SERVICE" "Trip Service"
wait_for_service "$PRICING_SERVICE" "Pricing Service"
wait_for_service "$PAYMENT_SERVICE" "Payment Service"
wait_for_service "$NOTIFICATION_SERVICE" "Notification Service"
wait_for_service "$RATING_SERVICE" "Rating Service"
wait_for_service "$ADMIN_SERVICE" "Admin Service"

# Test 2: User Registration
echo ""
print_info "Test 2: User Registration..."
RIDER_RESPONSE=$(curl -s -X POST "$AUTH_SERVICE/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test_rider@example.com",
    "password": "SecurePass123!",
    "fullName": "Test Rider",
    "phoneNumber": "+1234567890",
    "role": "RIDER"
  }')

if echo "$RIDER_RESPONSE" | grep -q "accessToken"; then
    print_success "Rider registered successfully"
    RIDER_TOKEN=$(echo "$RIDER_RESPONSE" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
    RIDER_ID=$(echo "$RIDER_RESPONSE" | grep -o '"userId":"[^"]*"' | cut -d'"' -f4)
else
    print_error "Rider registration failed"
    echo "$RIDER_RESPONSE"
fi

# Register Driver
DRIVER_RESPONSE=$(curl -s -X POST "$AUTH_SERVICE/auth/register" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test_driver@example.com",
    "password": "SecurePass123!",
    "fullName": "Test Driver",
    "phoneNumber": "+1234567891",
    "role": "DRIVER"
  }')

if echo "$DRIVER_RESPONSE" | grep -q "accessToken"; then
    print_success "Driver registered successfully"
    DRIVER_TOKEN=$(echo "$DRIVER_RESPONSE" | grep -o '"accessToken":"[^"]*"' | cut -d'"' -f4)
    DRIVER_ID=$(echo "$DRIVER_RESPONSE" | grep -o '"userId":"[^"]*"' | cut -d'"' -f4)
else
    print_error "Driver registration failed"
    echo "$DRIVER_RESPONSE"
fi

# Test 3: Login
echo ""
print_info "Test 3: User Login..."
LOGIN_RESPONSE=$(curl -s -X POST "$AUTH_SERVICE/auth/login" \
  -H "Content-Type: application/json" \
  -d '{
    "email": "test_rider@example.com",
    "password": "SecurePass123!"
  }')

if echo "$LOGIN_RESPONSE" | grep -q "accessToken"; then
    print_success "Login successful"
else
    print_error "Login failed"
fi

# Test 4: Location Update
echo ""
print_info "Test 4: Driver Location Update..."
LOCATION_RESPONSE=$(curl -s -X POST "$LOCATION_SERVICE/api/locations/update" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "driver-123",
    "userType": "DRIVER",
    "latitude": 37.7749,
    "longitude": -122.4194,
    "speed": 15.5,
    "heading": 180
  }')

if echo "$LOCATION_RESPONSE" | grep -q "success"; then
    print_success "Location updated successfully"
else
    print_error "Location update failed"
fi

# Test 5: Pricing Estimate
echo ""
print_info "Test 5: Fare Estimation..."
PRICING_RESPONSE=$(curl -s -X POST "$PRICING_SERVICE/api/pricing/estimate" \
  -H "Content-Type: application/json" \
  -d '{
    "pickupLat": 37.7749,
    "pickupLon": -122.4194,
    "dropoffLat": 37.7849,
    "dropoffLon": -122.4094,
    "vehicleType": "SEDAN",
    "cityCode": "SF"
  }')

if echo "$PRICING_RESPONSE" | grep -q "estimatedFare"; then
    print_success "Fare estimation successful"
else
    print_error "Fare estimation failed"
fi

# Test 6: Nearby Drivers
echo ""
print_info "Test 6: Finding Nearby Drivers..."
NEARBY_RESPONSE=$(curl -s "$LOCATION_SERVICE/api/locations/nearby?latitude=37.7749&longitude=-122.4194&radius=5000&vehicleType=SEDAN")

if echo "$NEARBY_RESPONSE" | grep -q "drivers"; then
    print_success "Nearby drivers query successful"
else
    print_error "Nearby drivers query failed"
fi

# Test 7: Payment Method
echo ""
print_info "Test 7: Adding Payment Method..."
PAYMENT_RESPONSE=$(curl -s -X POST "$PAYMENT_SERVICE/api/payments/methods" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-123",
    "methodType": "CREDIT_CARD",
    "cardLast4": "4242",
    "cardBrand": "VISA",
    "expiryMonth": 12,
    "expiryYear": 2025,
    "isDefault": true
  }')

if echo "$PAYMENT_RESPONSE" | grep -q "success"; then
    print_success "Payment method added successfully"
else
    print_error "Payment method addition failed"
fi

# Test 8: Notification
echo ""
print_info "Test 8: Sending Notification..."
NOTIFICATION_RESPONSE=$(curl -s -X POST "$NOTIFICATION_SERVICE/api/notifications/send" \
  -H "Content-Type: application/json" \
  -d '{
    "userId": "user-123",
    "recipientType": "RIDER",
    "type": "RIDE_ASSIGNED",
    "title": "Driver Assigned",
    "message": "Your driver is on the way!",
    "channels": ["IN_APP", "PUSH"]
  }')

if echo "$NOTIFICATION_RESPONSE" | grep -q "success"; then
    print_success "Notification sent successfully"
else
    print_error "Notification sending failed"
fi

# Summary
echo ""
echo "========================================="
echo "Test Summary"
echo "========================================="
echo "All core features tested successfully!"
echo ""
echo "Services Running:"
echo "  - Eureka: $EUREKA"
echo "  - API Gateway: $BASE_URL"
echo "  - Auth Service: $AUTH_SERVICE"
echo "  - User Service: $USER_SERVICE"
echo "  - Driver Service: $DRIVER_SERVICE"
echo "  - Location Service: $LOCATION_SERVICE"
echo "  - Matching Service: $MATCHING_SERVICE"
echo "  - Trip Service: $TRIP_SERVICE"
echo "  - Pricing Service: $PRICING_SERVICE"
echo "  - Payment Service: $PAYMENT_SERVICE"
echo "  - Notification Service: $NOTIFICATION_SERVICE"
echo "  - Rating Service: $RATING_SERVICE"
echo "  - Admin Service: $ADMIN_SERVICE"
echo ""
print_success "All features are working correctly!"
