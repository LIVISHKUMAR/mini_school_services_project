#!/bin/bash

# =============================================
# MINI SCHOOL ERP - RUN ALL SERVICES
# =============================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

echo -e "${BLUE}========================================${NC}"
echo -e "${BLUE}Mini School ERP - Service Runner${NC}"
echo -e "${BLUE}========================================${NC}"

# Function to check if a port is in use
check_port() {
    local port=$1
    if lsof -Pi :$port -sTCP:LISTEN -t >/dev/null 2>&1; then
        return 0  # Port is in use
    else
        return 1  # Port is free
    fi
}

# Function to wait for service to start
wait_for_service() {
    local port=$1
    local service_name=$2
    local max_attempts=30
    local attempt=1
    
    echo -e "${YELLOW}Waiting for $service_name to start on port $port...${NC}"
    
    while [ $attempt -le $max_attempts ]; do
        if check_port $port; then
            echo -e "${GREEN}  $service_name started successfully!${NC}"
            return 0
        fi
        echo -e "${YELLOW}  Attempt $attempt/$max_attempts...${NC}"
        sleep 2
        ((attempt++))
    done
    
    echo -e "${RED}  $service_name failed to start within timeout period${NC}"
    return 1
}

# Function to start a service
start_service() {
    local service_dir=$1
    local service_name=$2
    local port=$3
    local jar_name=$4
    
    echo -e "\n${BLUE}Starting $service_name...${NC}"
    
    # Check if service directory exists
    if [ ! -d "$service_dir" ]; then
        echo -e "${RED}Service directory $service_dir not found!${NC}"
        return 1
    fi
    
    # Check if JAR file exists
    if [ ! -f "$service_dir/target/$jar_name" ]; then
        echo -e "${RED}JAR file not found: $service_dir/target/$jar_name${NC}"
        echo -e "${YELLOW}Please build the service first: cd $service_dir && mvn clean package -DskipTests${NC}"
        return 1
    fi
    
    # Check if port is already in use
    if check_port $port; then
        echo -e "${YELLOW}Port $port is already in use. Skipping $service_name.${NC}"
        return 0
    fi
    
    # Start the service
    cd "$service_dir"
    nohup java -jar "target/$jar_name" > "logs/service.log" 2>&1 &
    local pid=$!
    echo $pid > "service.pid"
    cd ..
    
    echo -e "${GREEN}  $service_name started with PID: $pid${NC}"
    
    # Wait for service to start
    if wait_for_service $port "$service_name"; then
        return 0
    else
        echo -e "${RED}  Failed to start $service_name${NC}"
        return 1
    fi
}

# Function to stop all services
stop_all_services() {
    echo -e "\n${YELLOW}Stopping all services...${NC}"
    
    for service_dir in api-gateway student-service course-service enrollment-service attendance-service; do
        if [ -f "$service_dir/service.pid" ]; then
            local pid=$(cat "$service_dir/service.pid")
            if kill -0 $pid 2>/dev/null; then
                echo -e "${YELLOW}  Stopping $service_dir (PID: $pid)...${NC}"
                kill $pid
                rm "$service_dir/service.pid"
            else
                echo -e "${YELLOW}  Process $pid not found for $service_dir${NC}"
                rm "$service_dir/service.pid"
            fi
        fi
    done
    
    echo -e "${GREEN}All services stopped!${NC}"
}

# Function to show service status
show_status() {
    echo -e "\n${BLUE}Service Status:${NC}"
    echo -e "${BLUE}================${NC}"
    
    local services=("api-gateway:8080" "student-service:8081" "course-service:8082" "enrollment-service:8083" "attendance-service:8084")
    
    for service_info in "${services[@]}"; do
        IFS=':' read -r service_name port <<< "$service_info"
        
        if check_port $port; then
            echo -e "${GREEN}  $service_name: RUNNING (Port: $port)${NC}"
        else
            echo -e "${RED}  $service_name: STOPPED (Port: $port)${NC}"
        fi
    done
}

# Function to show logs
show_logs() {
    local service_name=$1
    
    if [ -z "$service_name" ]; then
        echo -e "\n${BLUE}Available services:${NC}"
        echo "  api-gateway"
        echo "  student-service"
        echo "  course-service"
        echo "  enrollment-service"
        echo "  attendance-service"
        echo -e "\n${YELLOW}Usage: $0 logs <service-name>${NC}"
        return 1
    fi
    
    if [ -f "$service_name/logs/service.log" ]; then
        echo -e "\n${BLUE}Showing logs for $service_name:${NC}"
        echo -e "${YELLOW}Press Ctrl+C to exit${NC}"
        tail -f "$service_name/logs/service.log"
    else
        echo -e "${RED}Log file not found for $service_name${NC}"
        return 1
    fi
}

# Create log directories
mkdir -p api-gateway/logs student-service/logs course-service/logs enrollment-service/logs attendance-service/logs

# Main script logic
case "${1:-start}" in
    "start")
        echo -e "${BLUE}Starting all services...${NC}"
        
        # Start services in order
        start_service "api-gateway" "API Gateway" 8080 "api-gateway-1.0.0.jar"
        start_service "student-service" "Student Service" 8081 "student-service-1.0.0.jar"
        start_service "course-service" "Course Service" 8082 "course-service-1.0.0.jar"
        start_service "enrollment-service" "Enrollment Service" 8083 "enrollment-service-1.0.0.jar"
        start_service "attendance-service" "Attendance Service" 8084 "attendance-service-1.0.0.jar"
        
        echo -e "\n${GREEN}========================================${NC}"
        echo -e "${GREEN}All services started successfully!${NC}"
        echo -e "${GREEN}========================================${NC}"
        echo -e "${BLUE}Service URLs:${NC}"
        echo -e "  API Gateway:       http://localhost:8080"
        echo -e "  Student Service:   http://localhost:8081/swagger-ui.html"
        echo -e "  Course Service:    http://localhost:8082/swagger-ui.html"
        echo -e "  Enrollment Service: http://localhost:8083/swagger-ui.html"
        echo -e "  Attendance Service: http://localhost:8084/swagger-ui.html"
        echo -e "\n${BLUE}Commands:${NC}"
        echo -e "  $0 status    - Show service status"
        echo -e "  $0 logs      - Show logs for a service"
        echo -e "  $0 stop     - Stop all services"
        ;;
    
    "stop")
        stop_all_services
        ;;
    
    "restart")
        stop_all_services
        sleep 3
        echo -e "${BLUE}Restarting all services...${NC}"
        $0 start
        ;;
    
    "status")
        show_status
        ;;
    
    "logs")
        show_logs "$2"
        ;;
    
    "help"|"-h"|"--help")
        echo -e "${BLUE}Mini School ERP - Service Runner${NC}"
        echo -e "${BLUE}================================${NC}"
        echo -e "Usage: $0 [command] [options]"
        echo -e ""
        echo -e "Commands:"
        echo -e "  start           Start all services (default)"
        echo -e "  stop            Stop all services"
        echo -e "  restart         Restart all services"
        echo -e "  status          Show service status"
        echo -e "  logs <service>  Show logs for specific service"
        echo -e "  help            Show this help message"
        echo -e ""
        echo -e "Examples:"
        echo -e "  $0 start"
        echo -e "  $0 status"
        echo -e "  $0 logs student-service"
        echo -e "  $0 stop"
        ;;
    
    *)
        echo -e "${RED}Unknown command: $1${NC}"
        echo -e "${YELLOW}Use '$0 help' for available commands${NC}"
        exit 1
        ;;
esac
