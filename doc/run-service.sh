#!/bin/bash

# =============================================
# MINI SCHOOL ERP - INDIVIDUAL SERVICE RUNNER
# =============================================

set -e

# Colors for output
RED='\033[0;31m'
GREEN='\033[0;32m'
YELLOW='\033[1;33m'
BLUE='\033[0;34m'
NC='\033[0m' # No Color

# Service configurations
declare -A SERVICES=(
    ["gateway"]="api-gateway:8080:api-gateway-1.0.0.jar"
    ["student"]="student-service:8081:student-service-1.0.0.jar"
    ["course"]="course-service:8082:course-service-1.0.0.jar"
    ["enrollment"]="enrollment-service:8083:enrollment-service-1.0.0.jar"
    ["attendance"]="attendance-service:8084:attendance-service-1.0.0.jar"
)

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
    local service_key=$1
    local service_info=${SERVICES[$service_key]}
    
    if [ -z "$service_info" ]; then
        echo -e "${RED}Unknown service: $service_key${NC}"
        echo -e "${YELLOW}Available services: ${!SERVICES[@]}${NC}"
        return 1
    fi
    
    IFS=':' read -r service_dir port jar_name <<< "$service_info"
    local service_name=$(echo $service_dir | sed 's/-service//' | sed 's/api-gateway/API Gateway/')
    
    echo -e "\n${BLUE}Starting $service_name...${NC}"
    
    # Check if service directory exists
    if [ ! -d "$service_dir" ]; then
        echo -e "${RED}Service directory $service_dir not found!${NC}"
        return 1
    fi
    
    # Check if JAR file exists
    if [ ! -f "$service_dir/target/$jar_name" ]; then
        echo -e "${RED}JAR file not found: $service_dir/target/$jar_name${NC}"
        echo -e "${YELLOW}Building the service first...${NC}"
        cd "$service_dir"
        mvn clean package -DskipTests
        cd ..
        
        if [ ! -f "$service_dir/target/$jar_name" ]; then
            echo -e "${RED}Build failed. Please check the service code.${NC}"
            return 1
        fi
    fi
    
    # Check if port is already in use
    if check_port $port; then
        echo -e "${YELLOW}Port $port is already in use. $service_name might already be running.${NC}"
        echo -e "${YELLOW}Use '$0 stop $service_key' to stop it first.${NC}"
        return 1
    fi
    
    # Create log directory
    mkdir -p "$service_dir/logs"
    
    # Start the service
    cd "$service_dir"
    nohup java -jar "target/$jar_name" > "logs/service.log" 2>&1 &
    local pid=$!
    echo $pid > "service.pid"
    cd ..
    
    echo -e "${GREEN}  $service_name started with PID: $pid${NC}"
    
    # Wait for service to start
    if wait_for_service $port "$service_name"; then
        echo -e "\n${GREEN}Service started successfully!${NC}"
        echo -e "${BLUE}URL: http://localhost:$port${NC}"
        if [ "$service_key" = "student" ] || [ "$service_key" = "course" ] || [ "$service_key" = "enrollment" ] || [ "$service_key" = "attendance" ]; then
            echo -e "${BLUE}Swagger UI: http://localhost:$port/swagger-ui.html${NC}"
        fi
        echo -e "${BLUE}Logs: $service_dir/logs/service.log${NC}"
        return 0
    else
        echo -e "${RED}  Failed to start $service_name${NC}"
        echo -e "${YELLOW}Check logs: $service_dir/logs/service.log${NC}"
        return 1
    fi
}

# Function to stop a service
stop_service() {
    local service_key=$1
    local service_info=${SERVICES[$service_key]}
    
    if [ -z "$service_info" ]; then
        echo -e "${RED}Unknown service: $service_key${NC}"
        echo -e "${YELLOW}Available services: ${!SERVICES[@]}${NC}"
        return 1
    fi
    
    IFS=':' read -r service_dir port jar_name <<< "$service_info"
    local service_name=$(echo $service_dir | sed 's/-service//' | sed 's/api-gateway/API Gateway/')
    
    echo -e "\n${BLUE}Stopping $service_name...${NC}"
    
    if [ -f "$service_dir/service.pid" ]; then
        local pid=$(cat "$service_dir/service.pid")
        if kill -0 $pid 2>/dev/null; then
            echo -e "${YELLOW}  Stopping $service_name (PID: $pid)...${NC}"
            kill $pid
            
            # Wait for process to stop
            local count=0
            while kill -0 $pid 2>/dev/null && [ $count -lt 10 ]; do
                sleep 1
                ((count++))
            done
            
            if kill -0 $pid 2>/dev/null; then
                echo -e "${YELLOW}  Force stopping $service_name...${NC}"
                kill -9 $pid
            fi
            
            rm "$service_dir/service.pid"
            echo -e "${GREEN}  $service_name stopped successfully!${NC}"
        else
            echo -e "${YELLOW}  Process $pid not found for $service_name${NC}"
            rm "$service_dir/service.pid"
        fi
    else
        echo -e "${YELLOW}  No PID file found for $service_name${NC}"
        # Try to find and kill process by port
        local pid=$(lsof -ti:$port)
        if [ -n "$pid" ]; then
            echo -e "${YELLOW}  Found process $pid on port $port, stopping...${NC}"
            kill $pid
        fi
    fi
}

# Function to show service status
show_status() {
    local service_key=$1
    
    if [ -n "$service_key" ]; then
        # Show status for specific service
        local service_info=${SERVICES[$service_key]}
        if [ -z "$service_info" ]; then
            echo -e "${RED}Unknown service: $service_key${NC}"
            return 1
        fi
        
        IFS=':' read -r service_dir port jar_name <<< "$service_info"
        local service_name=$(echo $service_dir | sed 's/-service//' | sed 's/api-gateway/API Gateway/')
        
        echo -e "\n${BLUE}$service_name Status:${NC}"
        echo -e "${BLUE}==================${NC}"
        
        if check_port $port; then
            echo -e "${GREEN}  Status: RUNNING${NC}"
            echo -e "${GREEN}  Port: $port${NC}"
            echo -e "${GREEN}  URL: http://localhost:$port${NC}"
            
            if [ -f "$service_dir/service.pid" ]; then
                local pid=$(cat "$service_dir/service.pid")
                echo -e "${GREEN}  PID: $pid${NC}"
            fi
        else
            echo -e "${RED}  Status: STOPPED${NC}"
            echo -e "${RED}  Port: $port${NC}"
        fi
        
        if [ -f "$service_dir/logs/service.log" ]; then
            echo -e "${BLUE}  Logs: $service_dir/logs/service.log${NC}"
        fi
    else
        # Show status for all services
        echo -e "\n${BLUE}All Services Status:${NC}"
        echo -e "${BLUE}===================${NC}"
        
        for service_key in "${!SERVICES[@]}"; do
            local service_info=${SERVICES[$service_key]}
            IFS=':' read -r service_dir port jar_name <<< "$service_info"
            local service_name=$(echo $service_dir | sed 's/-service//' | sed 's/api-gateway/API Gateway/')
            
            if check_port $port; then
                echo -e "${GREEN}  $service_name: RUNNING (Port: $port)${NC}"
            else
                echo -e "${RED}  $service_name: STOPPED (Port: $port)${NC}"
            fi
        done
    fi
}

# Function to show logs
show_logs() {
    local service_key=$1
    local service_info=${SERVICES[$service_key]}
    
    if [ -z "$service_info" ]; then
        echo -e "${RED}Unknown service: $service_key${NC}"
        echo -e "${YELLOW}Available services: ${!SERVICES[@]}${NC}"
        return 1
    fi
    
    IFS=':' read -r service_dir port jar_name <<< "$service_info"
    local service_name=$(echo $service_dir | sed 's/-service//' | sed 's/api-gateway/API Gateway/')
    
    if [ -f "$service_dir/logs/service.log" ]; then
        echo -e "\n${BLUE}Showing logs for $service_name:${NC}"
        echo -e "${YELLOW}Press Ctrl+C to exit${NC}"
        tail -f "$service_dir/logs/service.log"
    else
        echo -e "${RED}Log file not found for $service_name${NC}"
        echo -e "${YELLOW}Start the service first: $0 start $service_key${NC}"
        return 1
    fi
}

# Main script logic
case "${1:-help}" in
    "start")
        if [ -z "$2" ]; then
            echo -e "${RED}Service name required${NC}"
            echo -e "${YELLOW}Usage: $0 start <service>${NC}"
            echo -e "${YELLOW}Available services: ${!SERVICES[@]}${NC}"
            exit 1
        fi
        start_service "$2"
        ;;
    
    "stop")
        if [ -z "$2" ]; then
            echo -e "${RED}Service name required${NC}"
            echo -e "${YELLOW}Usage: $0 stop <service>${NC}"
            echo -e "${YELLOW}Available services: ${!SERVICES[@]}${NC}"
            exit 1
        fi
        stop_service "$2"
        ;;
    
    "restart")
        if [ -z "$2" ]; then
            echo -e "${RED}Service name required${NC}"
            echo -e "${YELLOW}Usage: $0 restart <service>${NC}"
            echo -e "${YELLOW}Available services: ${!SERVICES[@]}${NC}"
            exit 1
        fi
        stop_service "$2"
        sleep 2
        start_service "$2"
        ;;
    
    "status")
        show_status "$2"
        ;;
    
    "logs")
        if [ -z "$2" ]; then
            echo -e "${RED}Service name required${NC}"
            echo -e "${YELLOW}Usage: $0 logs <service>${NC}"
            echo -e "${YELLOW}Available services: ${!SERVICES[@]}${NC}"
            exit 1
        fi
        show_logs "$2"
        ;;
    
    "help"|"-h"|"--help")
        echo -e "${BLUE}Mini School ERP - Individual Service Runner${NC}"
        echo -e "${BLUE}=============================================${NC}"
        echo -e "Usage: $0 [command] <service>"
        echo -e ""
        echo -e "Commands:"
        echo -e "  start <service>    Start a specific service"
        echo -e "  stop <service>     Stop a specific service"
        echo -e "  restart <service>  Restart a specific service"
        echo -e "  status [service]   Show service status"
        echo -e "  logs <service>     Show logs for specific service"
        echo -e "  help               Show this help message"
        echo -e ""
        echo -e "Available Services:"
        for service_key in "${!SERVICES[@]}"; do
            local service_info=${SERVICES[$service_key]}
            IFS=':' read -r service_dir port jar_name <<< "$service_info"
            local service_name=$(echo $service_dir | sed 's/-service//' | sed 's/api-gateway/API Gateway/')
            echo -e "  $service_key          $service_name (Port: $port)"
        done
        echo -e ""
        echo -e "Examples:"
        echo -e "  $0 start gateway"
        echo -e "  $0 start student"
        echo -e "  $0 status"
        echo -e "  $0 logs student"
        echo -e "  $0 stop gateway"
        ;;
    
    *)
        echo -e "${RED}Unknown command: $1${NC}"
        echo -e "${YELLOW}Use '$0 help' for available commands${NC}"
        exit 1
        ;;
esac
