#!/bin/bash

# =============================================
# MINI SCHOOL ERP - QUICK START
# =============================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Mini School ERP - Quick Start${NC}"
echo -e "${BLUE}========================================${NC}"

# Function to check if command exists
command_exists() {
    command -v "$1" >/dev/null 2>&1
}

# Function to check if PostgreSQL is running
check_postgresql() {
    if command_exists pgrep; then
        pgrep -x "postgres" >/dev/null 2>&1
    elif command_exists ps; then
        ps aux | grep postgres | grep -v grep >/dev/null 2>&1
    else
        echo -e "${YELLOW}Cannot check PostgreSQL status. Please ensure it's running.${NC}"
        return 0
    fi
}

# Function to check if port is available
check_port() {
    local port=$1
    if command_exists lsof; then
        ! lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1
    elif command_exists netstat; then
        ! netstat -tlnp 2>/dev/null | grep ":$port " >/dev/null 2>&1
    else
        echo -e "${YELLOW}Cannot check port $port. Please ensure it's available.${NC}"
        return 0
    fi
}

# Step 1: Check prerequisites
echo -e "\n${YELLOW}Step 1: Checking prerequisites...${NC}"

if ! command_exists java; then
    echo -e "${RED}Java is not installed. Please install Java 11 or higher.${NC}"
    exit 1
fi

JAVA_VERSION=$(java -version 2>&1 | head -1 | cut -d'"' -f2 | sed 's/^1\.//' | cut -d'.' -f1)
if [ "$JAVA_VERSION" -lt 11 ]; then
    echo -e "${RED}Java 11 or higher is required. Current version: $JAVA_VERSION${NC}"
    exit 1
fi
echo -e "${GREEN}  Java version: $JAVA_VERSION${NC}"

if ! command_exists mvn; then
    echo -e "${RED}Maven is not installed. Please install Maven 3.6+${NC}"
    exit 1
fi
echo -e "${GREEN}  Maven version: $(mvn -version | head -1)${NC}"

if ! check_postgresql; then
    echo -e "${RED}PostgreSQL is not running. Please start PostgreSQL first.${NC}"
    echo -e "${YELLOW}On Linux: sudo systemctl start postgresql${NC}"
    echo -e "${YELLOW}On macOS: brew services start postgresql${NC}"
    echo -e "${YELLOW}On Windows: net start postgresql-x64-13${NC}"
    exit 1
fi
echo -e "${GREEN}  PostgreSQL is running${NC}"

# Check if required ports are available
echo -e "${YELLOW}Checking port availability...${NC}"
ports=(8080 8081 8082 8083 8084)
for port in "${ports[@]}"; do
    if ! check_port $port; then
        echo -e "${YELLOW}  Port $port is already in use${NC}"
    else
        echo -e "${GREEN}  Port $port is available${NC}"
    fi
done

# Step 2: Build project
echo -e "\n${YELLOW}Step 2: Building project...${NC}"
echo -e "${BLUE}This may take a few minutes...${NC}"

if mvn clean install -DskipTests; then
    echo -e "${GREEN}  Project built successfully!${NC}"
else
    echo -e "${RED}  Build failed! Please check the error messages above.${NC}"
    exit 1
fi

# Step 3: Create log directories
echo -e "\n${YELLOW}Step 3: Setting up log directories...${NC}"
mkdir -p api-gateway/logs student-service/logs course-service/logs enrollment-service/logs attendance-service/logs
echo -e "${GREEN}  Log directories created${NC}"

# Step 4: Start services
echo -e "\n${YELLOW}Step 4: Starting services...${NC}"

# Function to start service in background
start_service_bg() {
    local service_dir=$1
    local service_name=$2
    local jar_name=$3
    
    echo -e "${YELLOW}  Starting $service_name...${NC}"
    cd "$service_dir"
    nohup java -jar "target/$jar_name" > "logs/service.log" 2>&1 &
    local pid=$!
    echo $pid > "service.pid"
    cd ..
    echo -e "${GREEN}    $service_name started (PID: $pid)${NC}"
}

# Start services
start_service_bg "api-gateway" "API Gateway" "api-gateway-1.0.0.jar"
sleep 5

start_service_bg "student-service" "Student Service" "student-service-1.0.0.jar"
sleep 3

# Check if other services exist before starting
if [ -f "course-service/target/course-service-1.0.0.jar" ]; then
    start_service_bg "course-service" "Course Service" "course-service-1.0.0.jar"
    sleep 3
fi

if [ -f "enrollment-service/target/enrollment-service-1.0.0.jar" ]; then
    start_service_bg "enrollment-service" "Enrollment Service" "enrollment-service-1.0.0.jar"
    sleep 3
fi

if [ -f "attendance-service/target/attendance-service-1.0.0.jar" ]; then
    start_service_bg "attendance-service" "Attendance Service" "attendance-service-1.0.0.jar"
    sleep 3
fi

# Step 5: Verify services are running
echo -e "\n${YELLOW}Step 5: Verifying services...${NC}"
sleep 10

echo -e "${BLUE}Service Status:${NC}"
echo -e "${BLUE}==============${NC}"

services=("api-gateway:8080:API Gateway" "student-service:8081:Student Service")
if [ -f "course-service/target/course-service-1.0.0.jar" ]; then
    services+=("course-service:8082:Course Service")
fi
if [ -f "enrollment-service/target/enrollment-service-1.0.0.jar" ]; then
    services+=("enrollment-service:8083:Enrollment Service")
fi
if [ -f "attendance-service/target/attendance-service-1.0.0.jar" ]; then
    services+=("attendance-service:8084:Attendance Service")
fi

all_running=true
for service_info in "${services[@]}"; do
    IFS=':' read -r service_dir port service_name <<< "$service_info"
    
    if check_port $port; then
        echo -e "${GREEN}  $service_name: RUNNING (http://localhost:$port)${NC}"
    else
        echo -e "${RED}  $service_name: FAILED (Port: $port)${NC}"
        all_running=false
    fi
done

# Step 6: Display success message
echo -e "\n${GREEN}========================================${NC}"
echo -e "${GREEN}Quick Start Complete!${NC}"
echo -e "${GREEN}========================================${NC}"

if $all_running; then
    echo -e "${BLUE}All services are running successfully!${NC}"
else
    echo -e "${YELLOW}Some services may have failed to start. Check the logs.${NC}"
fi

echo -e "\n${BLUE}Service URLs:${NC}"
echo -e "  API Gateway:       http://localhost:8080"
echo -e "  Student Service:   http://localhost:8081/swagger-ui.html"
if [ -f "course-service/target/course-service-1.0.0.jar" ]; then
    echo -e "  Course Service:    http://localhost:8082/swagger-ui.html"
fi
if [ -f "enrollment-service/target/enrollment-service-1.0.0.jar" ]; then
    echo -e "  Enrollment Service: http://localhost:8083/swagger-ui.html"
fi
if [ -f "attendance-service/target/attendance-service-1.0.0.jar" ]; then
    echo -e "  Attendance Service: http://localhost:8084/swagger-ui.html"
fi

echo -e "\n${BLUE}Useful Commands:${NC}"
echo -e "  Check status:       ./run-all-services.sh status"
echo -e "  Stop services:     ./run-all-services.sh stop"
echo -e "  View logs:         ./run-all-services.sh logs <service>"
echo -e "  Restart services:  ./run-all-services.sh restart"
echo -e "  Individual service: ./run-service.sh <start|stop|restart> <service>"

echo -e "\n${BLUE}API Examples:${NC}"
echo -e "  Get all students:  curl http://localhost:8080/api/students"
echo -e "  Health check:      curl http://localhost:8080/actuator/health"

echo -e "\n${GREEN}Happy Coding!${NC}"
