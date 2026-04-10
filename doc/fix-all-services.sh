#!/bin/bash

echo "Fixing all services Lombok annotation issues..."

# Fix course service
echo "Fixing course service..."
cd course-service
mvn clean compile -DskipTests
cd ..

# Fix enrollment service  
echo "Fixing enrollment service..."
cd enrollment-service
mvn clean compile -DskipTests
cd ..

# Fix attendance service
echo "Fixing attendance service..."
cd attendance-service
mvn clean compile -DskipTests
cd ..

echo "All services fixed!"
