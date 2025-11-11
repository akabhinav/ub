#!/bin/bash

set -e

echo "========================================="
echo "Uber Platform - Startup Script"
echo "========================================="

# Colors
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
NC='\033[0m'

print_success() {
    echo -e "${GREEN}✓ $1${NC}"
}

print_info() {
    echo -e "${YELLOW}→ $1${NC}"
}

# Check prerequisites
print_info "Checking prerequisites..."

if ! command -v docker &> /dev/null; then
    echo "Docker is not installed. Please install Docker first."
    exit 1
fi

if ! command -v docker-compose &> /dev/null; then
    echo "Docker Compose is not installed. Please install Docker Compose first."
    exit 1
fi

if ! command -v mvn &> /dev/null; then
    echo "Maven is not installed. Please install Maven first."
    exit 1
fi

if ! command -v java &> /dev/null; then
    echo "Java is not installed. Please install Java 21 first."
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -n 1 | awk -F '"' '{print $2}')
print_success "Java version: $JAVA_VERSION"

# Build all services
print_info "Building all services..."
mvn clean install -DskipTests

if [ $? -eq 0 ]; then
    print_success "Build completed successfully"
else
    echo "Build failed. Please fix the errors and try again."
    exit 1
fi

# Start infrastructure services first
print_info "Starting infrastructure services..."
docker-compose up -d postgres-auth postgres-users postgres-drivers postgres-matching postgres-trips postgres-pricing postgres-payments postgres-ratings postgres-admin mongodb redis elasticsearch kafka zookeeper

sleep 10
print_success "Infrastructure services started"

# Start service discovery
print_info "Starting Service Discovery..."
docker-compose up -d service-discovery

sleep 20
print_success "Service Discovery started"

# Start all microservices
print_info "Starting all microservices..."
docker-compose up -d

print_success "All services are starting..."

# Wait for services to be ready
print_info "Waiting for services to be ready (this may take 2-3 minutes)..."
sleep 60

# Check service health
echo ""
echo "========================================="
echo "Service Health Check"
echo "========================================="

check_service() {
    local url=$1
    local name=$2

    if curl -s -f "$url/actuator/health" > /dev/null 2>&1; then
        print_success "$name is healthy"
        return 0
    else
        echo "  ✗ $name is not responding"
        return 1
    fi
}

check_service "http://localhost:8761" "Eureka (Service Discovery)"
check_service "http://localhost:8080" "API Gateway"
check_service "http://localhost:8081" "Auth Service"
check_service "http://localhost:8082" "User Service"
check_service "http://localhost:8083" "Driver Service"
check_service "http://localhost:8084" "Location Service"
check_service "http://localhost:8085" "Ride Matching Service"
check_service "http://localhost:8086" "Trip Service"
check_service "http://localhost:8087" "Pricing Service"
check_service "http://localhost:8088" "Payment Service"
check_service "http://localhost:8089" "Notification Service"
check_service "http://localhost:8090" "Rating Service"
check_service "http://localhost:8091" "Admin Service"

echo ""
echo "========================================="
echo "Uber Platform Started Successfully!"
echo "========================================="
echo ""
echo "Service URLs:"
echo "  - Eureka Dashboard: http://localhost:8761"
echo "  - API Gateway: http://localhost:8080"
echo "  - Auth Service: http://localhost:8081"
echo "  - User Service: http://localhost:8082"
echo "  - Driver Service: http://localhost:8083"
echo "  - Location Service: http://localhost:8084"
echo "  - Matching Service: http://localhost:8085"
echo "  - Trip Service: http://localhost:8086"
echo "  - Pricing Service: http://localhost:8087"
echo "  - Payment Service: http://localhost:8088"
echo "  - Notification Service: http://localhost:8089"
echo "  - Rating Service: http://localhost:8090"
echo "  - Admin Service: http://localhost:8091"
echo ""
echo "Infrastructure:"
echo "  - PostgreSQL: localhost:5432-5440"
echo "  - MongoDB: localhost:27017"
echo "  - Redis: localhost:6379"
echo "  - Elasticsearch: localhost:9200"
echo "  - Kafka: localhost:9092"
echo ""
echo "To run feature tests:"
echo "  ./test-all-features.sh"
echo ""
echo "To view logs:"
echo "  docker-compose logs -f [service-name]"
echo ""
echo "To stop all services:"
echo "  docker-compose down"
echo ""
