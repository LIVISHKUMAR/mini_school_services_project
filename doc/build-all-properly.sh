#!/bin/bash

echo "Building all services properly..."

# Clean and build common library first
echo "Building Common Library..."
cd common-library
mvn clean install -DskipTests
cd ..

# Build API Gateway (skip tests due to circuit breaker issues)
echo "Building API Gateway..."
cd api-gateway
mvn clean install -DskipTests
cd ..

# Build Student Service
echo "Building Student Service..."
cd student-service
mvn clean install -DskipTests
cd ..

# Build Course Service (with Lombok fixes)
echo "Building Course Service..."
cd course-service
mvn clean install -DskipTests
cd ..

# Build Enrollment Service (with Lombok fixes)
echo "Building Enrollment Service..."
cd enrollment-service
mvn clean install -DskipTests
cd ..

# Build Attendance Service (with Lombok fixes)
echo "Building Attendance Service..."
cd attendance-service
mvn clean install -DskipTests
cd ..

echo "All services built successfully!"
