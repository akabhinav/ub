#!/bin/bash

# User Service Startup Script

set -e

echo "========================================="
echo "Starting Uber User Service"
echo "========================================="

# Check if Java is installed
if ! command -v java &> /dev/null; then
    echo "Error: Java is not installed. Please install Java 21 or higher."
    exit 1
fi

# Check Java version
JAVA_VERSION=$(java -version 2>&1 | awk -F '"' '/version/ {print $2}' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 21 ]; then
    echo "Error: Java 21 or higher is required. Current version: $JAVA_VERSION"
    exit 1
fi

# Check if PostgreSQL is accessible
echo "Checking PostgreSQL connection..."
if ! pg_isready -h localhost -p 5432 &> /dev/null; then
    echo "Warning: PostgreSQL is not accessible on localhost:5432"
    echo "Please ensure PostgreSQL is running."
fi

# Check if Redis is accessible
echo "Checking Redis connection..."
if ! redis-cli -h localhost -p 6379 ping &> /dev/null; then
    echo "Warning: Redis is not accessible on localhost:6379"
    echo "Please ensure Redis is running."
fi

# Set profile (default to dev if not specified)
PROFILE=${1:-dev}
echo "Using profile: $PROFILE"

# Build the project if needed
if [ ! -f "target/user-service-1.0.0.jar" ]; then
    echo "Building project..."
    mvn clean package -DskipTests
fi

# Start the service
echo "========================================="
echo "Starting User Service on port 8082"
echo "Profile: $PROFILE"
echo "========================================="

java -Xms512m -Xmx1024m \
     -XX:+UseG1GC \
     -XX:+UseContainerSupport \
     -Dspring.profiles.active=$PROFILE \
     -jar target/user-service-1.0.0.jar

echo "User Service stopped."
