#!/bin/bash

# =============================================
# MINI SCHOOL ERP - BUILD ALL SERVICES INDIVIDUALLY
# =============================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Mini School ERP - Individual Build${NC}"
echo -e "${BLUE}========================================${NC}"

# Function to build a service
build_service() {
    local service_dir=$1
    local service_name=$2
    
    echo -e "\n${YELLOW}Building $service_name...${NC}"
    
    if [ ! -d "$service_dir" ]; then
        echo -e "${RED}Service directory $service_dir not found!${NC}"
        return 1
    fi
    
    cd "$service_dir"
    
    if mvn clean install -DskipTests; then
        echo -e "${GREEN}  $service_name built successfully!${NC}"
        cd ..
        return 0
    else
        echo -e "${RED}  $service_name build failed!${NC}"
        cd ..
        return 1
    fi
}

# Build services in order
echo -e "\n${BLUE}Building services in dependency order...${NC}"

# 1. Build common library first
build_service "common-library" "Common Library"

# 2. Build other services
build_service "api-gateway" "API Gateway"
build_service "student-service" "Student Service"
build_service "course-service" "Course Service"
build_service "enrollment-service" "Enrollment Service"
build_service "attendance-service" "Attendance Service"

echo -e "\n${GREEN}========================================${NC}"
echo -e "${GREEN}All services built successfully!${NC}"
echo -e "${GREEN}========================================${NC}"

echo -e "\n${BLUE}JAR Files Locations:${NC}"
echo -e "  API Gateway:       api-gateway/target/api-gateway-1.0.0.jar"
echo -e "  Student Service:   student-service/target/student-service-1.0.0.jar"
echo -e "  Course Service:    course-service/target/course-service-1.0.0.jar"
echo -e "  Enrollment Service: enrollment-service/target/enrollment-service-1.0.0.jar"
echo -e "  Attendance Service: attendance-service/target/attendance-service-1.0.0.jar"

echo -e "\n${BLUE}Next steps:${NC}"
echo -e "1. Run all services:     ./run-all-services.sh start"
echo -e "2. Or run individually:  ./run-service.sh start <service>"
echo -e "3. Or use quick start:    ./quick-start.sh"
