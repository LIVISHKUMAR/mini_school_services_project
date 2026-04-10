# Mini School ERP - Run Guide

## Prerequisites

### Required Software
- **Java 11+** (Java 17 recommended)
- **Maven 3.6+**
- **PostgreSQL** (running on port 5432)
- **Git** (for version control)

### System Requirements
- Minimum 4GB RAM
- 10GB free disk space
- Windows/Linux/macOS

---

## Database Setup

### 1. Install PostgreSQL
```bash
# Windows (using Chocolatey)
choco install postgresql

# Ubuntu/Debian
sudo apt-get install postgresql postgresql-contrib

# macOS (using Homebrew)
brew install postgresql
```

### 2. Start PostgreSQL Service
```bash
# Windows
net start postgresql-x64-13

# Linux
sudo systemctl start postgresql
sudo systemctl enable postgresql

# macOS
brew services start postgresql
```

### 3. Create Databases
```bash
# Connect to PostgreSQL
psql -U postgres

# Create databases (run these commands in psql)
CREATE DATABASE student_db;
CREATE DATABASE course_db;
CREATE DATABASE enrollment_db;
CREATE DATABASE attendance_db;

# Exit psql
\q
```

---

## Build & Run Instructions

### Option 1: Run All Services (Recommended)

#### Using Bash Script (Linux/macOS)
```bash
# Make script executable (Linux/macOS only)
chmod +x build-all.sh

# Run complete build (uses individual builds to avoid reactor issues)
./build-all.sh

# Run all services
./run-all-services.sh start

# Alternative: Quick start (build + run)
./quick-start.sh
```

#### Using PowerShell (Windows)
```powershell
# Navigate to project root
cd d:\mini-school-erp

# Build all services (uses individual builds to avoid reactor issues)
./build-all.sh

# Run all services
.\run-all-services.ps1 start

# Alternative: Quick start (build + run)
.\quick-start.ps1
```

#### Note on Maven Reactor Issue
Due to a Maven reactor duplication issue with the common-library module, the build scripts use individual service builds instead of reactor builds. If you prefer to use Maven directly:

```bash
# Build services individually (recommended)
cd common-library && mvn clean install -DskipTests && cd ..
cd api-gateway && mvn clean install -DskipTests && cd ..
cd student-service && mvn clean install -DskipTests && cd ..
# ... continue for other services

# Or use the individual build script
./build-all-individually.sh
```

### Option 2: Individual Service Setup

#### Step 1: Build Common Library
```bash
cd common-library
mvn clean install -DskipTests
cd ..
```

#### Step 2: Build Each Service
```bash
# API Gateway
cd api-gateway
mvn clean package -DskipTests
cd ..

# Student Service
cd student-service
mvn clean package -DskipTests
cd ..

# Course Service
cd course-service
mvn clean package -DskipTests
cd ..

# Enrollment Service
cd enrollment-service
mvn clean package -DskipTests
cd ..

# Attendance Service
cd attendance-service
mvn clean package -DskipTests
cd ..
```

---

## Running Services

### Method 1: Manual Startup (Recommended for Development)

#### Start Services in Order:
```bash
# 1. Start API Gateway (Port 8080)
cd api-gateway
java -jar target/api-gateway-1.0.0.jar

# 2. Start Student Service (Port 8081)
cd student-service
java -jar target/student-service-1.0.0.jar

# 3. Start Course Service (Port 8082)
cd course-service
java -jar target/course-service-1.0.0.jar

# 4. Start Enrollment Service (Port 8083)
cd enrollment-service
java -jar target/enrollment-service-1.0.0.jar

# 5. Start Attendance Service (Port 8084)
cd attendance-service
java -jar target/attendance-service-1.0.0.jar
```

### Method 2: Background Processes (Linux/macOS)
```bash
# Start all services in background
cd api-gateway && java -jar target/api-gateway-1.0.0.jar &
cd student-service && java -jar target/student-service-1.0.0.jar &
cd course-service && java -jar target/course-service-1.0.0.jar &
cd enrollment-service && java -jar target/enrollment-service-1.0.0.jar &
cd attendance-service && java -jar target/attendance-service-1.0.0.jar &

# Check running processes
ps aux | grep java

# Stop all services
pkill -f "java -jar"
```

### Method 3: Background Processes (Windows PowerShell)
```powershell
# Start all services in background
Start-Process -FilePath "java" -ArgumentList "-jar", "target\api-gateway-1.0.0.jar" -WorkingDirectory "api-gateway"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\student-service-1.0.0.jar" -WorkingDirectory "student-service"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\course-service-1.0.0.jar" -WorkingDirectory "course-service"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\enrollment-service-1.0.0.jar" -WorkingDirectory "enrollment-service"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\attendance-service-1.0.0.jar" -WorkingDirectory "attendance-service"

# Stop all services
Get-Process | Where-Object {$_.ProcessName -eq "java"} | Stop-Process
```

---

## Stopping Services Properly

### Method 1: Using Scripts (Recommended)

#### Linux/macOS
```bash
# Stop all services gracefully
./run-all-services.sh stop

# Stop individual service
./run-service.sh stop student
./run-service.sh stop gateway
./run-service.sh stop course
./run-service.sh stop enrollment
./run-service.sh stop attendance

# Check status after stopping
./run-all-services.sh status
```

#### Windows PowerShell
```powershell
# Stop all services gracefully
.\run-all-services.ps1 stop

# Stop individual service
.\run-service.ps1 stop student
.\run-service.ps1 stop gateway
.\run-service.ps1 stop course
.\run-service.ps1 stop enrollment
.\run-service.ps1 stop attendance

# Check status after stopping
.\run-all-services.ps1 status
```

### Method 2: Manual Graceful Shutdown

#### Linux/macOS
```bash
# Find running Java processes
ps aux | grep "java -jar"

# Stop individual services by PID (graceful)
kill -SIGTERM <PID>

# Wait a few seconds, then force kill if needed
kill -SIGKILL <PID>

# Stop all Java processes gracefully
pkill -TERM -f "java -jar"

# Force kill if graceful doesn't work
pkill -KILL -f "java -jar"

# Alternative: Stop by port
lsof -ti:8080 | xargs kill -TERM    # API Gateway
lsof -ti:8081 | xargs kill -TERM    # Student Service
lsof -ti:8082 | xargs kill -TERM    # Course Service
lsof -ti:8083 | xargs kill -TERM    # Enrollment Service
lsof -ti:8084 | xargs kill -TERM    # Attendance Service
```

#### Windows PowerShell
```bash
# Find running Java processes
Get-Process | Where-Object {$_.ProcessName -eq "java"}

# Stop individual services by PID (graceful)
Stop-Process -Id <PID> -Force

# Stop all Java processes gracefully
Get-Process | Where-Object {$_.ProcessName -eq "java"} | Stop-Process

# Alternative: Stop by port
netstat -ano | findstr :8080
taskkill /PID <PID> /F

# Stop specific service ports
taskkill /F /PID $(netstat -ano | findstr :8080 | awk '{print $5}')    # API Gateway
taskkill /F /PID $(netstat -ano | findstr :8081 | awk '{print $5}')    # Student Service
taskkill /F /PID $(netstat -ano | findstr :8082 | awk '{print $5}')    # Course Service
taskkill /F /PID $(netstat -ano | findstr :8083 | awk '{print $5}')    # Enrollment Service
taskkill /F /PID $(netstat -ano | findstr :8084 | awk '{print $5}')    # Attendance Service
```

### Method 3: Service-Specific Shutdown

#### API Gateway (Port 8080)
```bash
# Linux/macOS
lsof -ti:8080 | xargs kill -TERM

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

#### Student Service (Port 8081)
```bash
# Linux/macOS
lsof -ti:8081 | xargs kill -TERM

# Windows
netstat -ano | findstr :8081
taskkill /PID <PID> /F
```

#### Course Service (Port 8082)
```bash
# Linux/macOS
lsof -ti:8082 | xargs kill -TERM

# Windows
netstat -ano | findstr :8082
taskkill /PID <PID> /F
```

#### Enrollment Service (Port 8083)
```bash
# Linux/macOS
lsof -ti:8083 | xargs kill -TERM

# Windows
netstat -ano | findstr :8083
taskkill /PID <PID> /F
```

#### Attendance Service (Port 8084)
```bash
# Linux/macOS
lsof -ti:8084 | xargs kill -TERM

# Windows
netstat -ano | findstr :8084
taskkill /PID <PID> /F
```

### Method 4: Clean Shutdown with Health Checks

#### Graceful Shutdown Sequence
```bash
# 1. Check service health before stopping
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
curl http://localhost:8082/actuator/health
curl http://localhost:8083/actuator/health
curl http://localhost:8084/actuator/health

# 2. Stop services in reverse order (dependencies first)
./run-service.sh stop attendance
./run-service.sh stop enrollment
./run-service.sh stop course
./run-service.sh stop student
./run-service.sh stop gateway

# 3. Wait for graceful shutdown
sleep 10

# 4. Verify all services are stopped
./run-all-services.sh status

# 5. Force kill if any processes remain
pkill -KILL -f "java -jar"
```

### Method 5: Advanced Process Management

#### Using Systemd (Linux)
```bash
# Create service files
sudo tee /etc/systemd/system/school-api-gateway.service > /dev/null <<EOF
[Unit]
Description=School API Gateway
After=network.target

[Service]
Type=simple
User=youruser
WorkingDirectory=/path/to/mini-school-erp/api-gateway
ExecStart=/usr/bin/java -jar target/api-gateway-1.0.0.jar
Restart=always
RestartSec=10

[Install]
WantedBy=multi-user.target
EOF

# Enable and start services
sudo systemctl enable school-api-gateway
sudo systemctl start school-api-gateway

# Stop services
sudo systemctl stop school-api-gateway
sudo systemctl stop school-student-service
sudo systemctl stop school-course-service
sudo systemctl stop school-enrollment-service
sudo systemctl stop school-attendance-service

# Check status
sudo systemctl status school-api-gateway
```

#### Using Windows Services
```powershell
# Install as Windows Service (requires NSSM or similar)
# Download NSSM: https://nssm.cc/download

# Install API Gateway as service
nssm install "School API Gateway" "C:\Program Files\Java\jdk-17\bin\java.exe"
nssm set "School API Gateway" Arguments "-jar D:\mini-school-erp\api-gateway\target\api-gateway-1.0.0.jar"
nssm set "School API Gateway" AppDirectory "D:\mini-school-erp\api-gateway"
nssm set "School API Gateway" DisplayName "School API Gateway"
nssm set "School API Gateway" Description "Mini School ERP API Gateway Service"

# Start/Stop Windows Services
net start "School API Gateway"
net stop "School API Gateway"

# Or using PowerShell
Start-Service -Name "School API Gateway"
Stop-Service -Name "School API Gateway"
```

---

## Service Lifecycle Management

### Startup Sequence
1. **PostgreSQL Database** (Port 5432)
2. **API Gateway** (Port 8080)
3. **Student Service** (Port 8081)
4. **Course Service** (Port 8082)
5. **Enrollment Service** (Port 8083)
6. **Attendance Service** (Port 8084)

### Shutdown Sequence (Reverse Order)
1. **Attendance Service** (Port 8084)
2. **Enrollment Service** (Port 8083)
3. **Course Service** (Port 8082)
4. **Student Service** (Port 8081)
5. **API Gateway** (Port 8080)
6. **PostgreSQL Database** (Port 5432) - Optional

### Health Verification After Shutdown
```bash
# Verify all ports are free
netstat -tlnp | grep :808
netstat -tlnp | grep :8081
netstat -tlnp | grep :8082
netstat -tlnp | grep :8083
netstat -tlnp | grep :8084

# Verify no Java processes running
ps aux | grep "java -jar" | grep -v grep

# Test that services are not responding
curl -s http://localhost:8080/actuator/health || echo "API Gateway stopped"
curl -s http://localhost:8081/actuator/health || echo "Student Service stopped"
curl -s http://localhost:8082/actuator/health || echo "Course Service stopped"
curl -s http://localhost:8083/actuator/health || echo "Enrollment Service stopped"
curl -s http://localhost:8084/actuator/health || echo "Attendance Service stopped"
```

---

## Service Endpoints

### API Gateway (Port 8080)
- **Base URL**: http://localhost:8080
- **Health Check**: http://localhost:8080/actuator/health
- **Routes**: 
  - Students: http://localhost:8080/api/students/**
  - Courses: http://localhost:8080/api/courses/**
  - Enrollments: http://localhost:8080/api/enrollments/**
  - Attendance: http://localhost:8080/api/attendances/**

### Student Service (Port 8081)
- **Base URL**: http://localhost:8081
- **Swagger UI**: http://localhost:8081/swagger-ui.html
- **API Docs**: http://localhost:8081/api-docs
- **Health Check**: http://localhost:8081/actuator/health

### Course Service (Port 8082)
- **Base URL**: http://localhost:8082
- **Swagger UI**: http://localhost:8082/swagger-ui.html

### Enrollment Service (Port 8083)
- **Base URL**: http://localhost:8083
- **Swagger UI**: http://localhost:8083/swagger-ui.html

### Attendance Service (Port 8084)
- **Base URL**: http://localhost:8084
- **Swagger UI**: http://localhost:8084/swagger-ui.html

---

## Quick Start Scripts

### Linux/macOS Quick Start
```bash
#!/bin/bash
# quick-start.sh

echo "Starting Mini School ERP..."

# Check if PostgreSQL is running
if ! pgrep -x "postgres" > /dev/null; then
    echo "PostgreSQL is not running. Please start PostgreSQL first."
    exit 1
fi

# Build project
echo "Building project..."
mvn clean install -DskipTests

# Start services
echo "Starting services..."
cd api-gateway && java -jar target/api-gateway-1.0.0.jar &
cd ../student-service && java -jar target/student-service-1.0.0.jar &
cd ../course-service && java -jar target/course-service-1.0.0.jar &
cd ../enrollment-service && java -jar target/enrollment-service-1.0.0.jar &
cd ../attendance-service && java -jar target/attendance-service-1.0.0.jar &

echo "All services started!"
echo "API Gateway: http://localhost:8080"
echo "Student Service: http://localhost:8081/swagger-ui.html"
```

### Windows PowerShell Quick Start
```powershell
# quick-start.ps1

Write-Host "Starting Mini School ERP..."

# Check if PostgreSQL is running
$postgres = Get-Process postgres -ErrorAction SilentlyContinue
if (-not $postgres) {
    Write-Host "PostgreSQL is not running. Please start PostgreSQL first."
    exit 1
}

# Build project
Write-Host "Building project..."
mvn clean install -DskipTests

# Start services
Write-Host "Starting services..."
Start-Process -FilePath "java" -ArgumentList "-jar", "target\api-gateway-1.0.0.jar" -WorkingDirectory "api-gateway"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\student-service-1.0.0.jar" -WorkingDirectory "student-service"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\course-service-1.0.0.jar" -WorkingDirectory "course-service"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\enrollment-service-1.0.0.jar" -WorkingDirectory "enrollment-service"
Start-Process -FilePath "java" -ArgumentList "-jar", "target\attendance-service-1.0.0.jar" -WorkingDirectory "attendance-service"

Write-Host "All services started!"
Write-Host "API Gateway: http://localhost:8080"
Write-Host "Student Service: http://localhost:8081/swagger-ui.html"
```

---

## Troubleshooting

### Common Issues

#### 1. Port Already in Use
```bash
# Check which process is using the port
netstat -tulpn | grep :8080  # Linux
netstat -ano | findstr :8080  # Windows

# Kill the process
kill -9 <PID>  # Linux
taskkill /PID <PID> /F  # Windows
```

#### 2. Database Connection Issues
```bash
# Check PostgreSQL status
sudo systemctl status postgresql  # Linux
Get-Service postgresql*  # Windows

# Test database connection
psql -U postgres -h localhost -d student_db
```

#### 3. Maven Build Failures
```bash
# Clean Maven repository
mvn dependency:purge-local-repository

# Rebuild project
mvn clean install -DskipTests

# Check Java version
java -version
mvn -version
```

#### 3a. Maven Reactor Duplicate Project Error
If you encounter this error:
```
[ERROR] Project 'com.school:common-library:1.0.0' is duplicated in the reactor
```

**Solution 1: Use individual builds**
```bash
# Use the provided build script
./build-all.sh

# Or build individually
cd common-library && mvn clean install -DskipTests && cd ..
cd api-gateway && mvn clean install -DskipTests && cd ..
cd student-service && mvn clean install -DskipTests && cd ..
# ... continue for other services
```

**Solution 2: Use the individual build script**
```bash
./build-all-individually.sh
```

**Solution 3: Temporarily remove common-library from root POM**
```bash
# Edit pom.xml and comment out common-library from modules
# <!-- <module>common-library</module> -->
# Then build common-library first, then build from root
```

#### 4. Service Startup Failures
```bash
# Check service logs
tail -f logs/application.log  # Linux
Get-Content logs/application.log -Wait  # Windows

# Check service health
curl http://localhost:8080/actuator/health
curl http://localhost:8081/actuator/health
```

#### 5. Services Won't Stop Properly
```bash
# Check what's running
ps aux | grep "java -jar"  # Linux
Get-Process | Where-Object {$_.ProcessName -eq "java"}  # Windows

# Force stop by port
lsof -ti:8080 | xargs kill -9  # Linux API Gateway
lsof -ti:8081 | xargs kill -9  # Linux Student Service
netstat -ano | findstr :8080  # Windows
taskkill /PID <PID> /F  # Windows

# Kill all Java processes
pkill -KILL -f "java -jar"  # Linux
Get-Process | Where-Object {$_.ProcessName -eq "java"} | Stop-Process -Force  # Windows

# Check if ports are still in use
netstat -tlnp | grep :808  # Linux
netstat -ano | findstr :808  # Windows
```

#### 6. Zombie Processes After Shutdown
```bash
# Find and kill zombie processes
ps aux | awk '$8 ~ /^Z/ { print $2 }' | xargs kill -9  # Linux

# Clean up PID files
rm -f */service.pid

# Restart services cleanly
./run-all-services.sh stop
sleep 5
./run-all-services.sh start
```

#### 7. Port Still in Use After Service Stop
```bash
# Find process using port
lsof -i :8080  # Linux
netstat -ano | findstr :8080  # Windows

# Wait for port to release (sometimes takes 30-60 seconds)
sleep 30

# Force release port
sudo fuser -k 8080/tcp  # Linux

# Or restart network service
sudo systemctl restart networking  # Linux
```

### Log Files Location
- **API Gateway**: `api-gateway/logs/application.log`
- **Student Service**: `student-service/logs/application.log`
- **Course Service**: `course-service/logs/application.log`
- **Enrollment Service**: `enrollment-service/logs/application.log`
- **Attendance Service**: `attendance-service/logs/application.log`

---

## Best Practices for Service Management

### Starting Services
1. **Always start in the correct order**: Database first, then API Gateway, then other services
2. **Check port availability** before starting each service
3. **Verify service health** after starting each one
4. **Use scripts** for consistent startup procedures

### Stopping Services
1. **Stop in reverse order**: Attendance, Enrollment, Course, Student, then API Gateway
2. **Use graceful shutdown** first (SIGTERM), then force kill (SIGKILL) if needed
3. **Wait for shutdown completion** before starting services again
4. **Verify all processes are stopped** before restart

### Monitoring Services
```bash
# Continuous monitoring
watch -n 5 'curl -s http://localhost:8080/actuator/health'

# Port monitoring
watch -n 2 'netstat -tlnp | grep :808'

# Process monitoring
watch -n 2 'ps aux | grep "java -jar"'
```

### Service Health Checks
```bash
# Comprehensive health check script
#!/bin/bash
services=("8080:API Gateway" "8081:Student Service" "8082:Course Service" "8083:Enrollment Service" "8084:Attendance Service")

for service_info in "${services[@]}"; do
    IFS=':' read -r port name <<< "$service_info"
    if curl -s --connect-timeout 3 http://localhost:$port/actuator/health > /dev/null; then
        echo "  $name: HEALTHY"
    else
        echo "  $name: UNHEALTHY"
    fi
done
```

### Backup and Recovery
```bash
# Backup configuration files
tar -czf school-erp-config-$(date +%Y%m%d).tar.gz */src/main/resources/application.properties

# Backup databases
pg_dump -U postgres student_db > student_db_backup.sql
pg_dump -U postgres course_db > course_db_backup.sql
pg_dump -U postgres enrollment_db > enrollment_db_backup.sql
pg_dump -U postgres attendance_db > attendance_db_backup.sql

# Restore databases
psql -U postgres -d student_db < student_db_backup.sql
```

### Performance Monitoring
```bash
# Monitor JVM memory usage
jstat -gc -t $(pgrep -f "java -jar") 5s

# Monitor system resources
top -p $(pgrep -f "java -jar")

# Monitor service response times
curl -w "@curl-format.txt" -o /dev/null -s http://localhost:8080/actuator/health
```

### Log Management
```bash
# Rotate logs when they get too large
find . -name "*.log" -size +100M -exec mv {} {}.old \;

# Compress old logs
find . -name "*.log.old" -exec gzip {} \;

# Clean up old compressed logs (older than 30 days)
find . -name "*.log.old.gz" -mtime +30 -delete
```

### Security Best Practices
```bash
# Check for open ports
nmap -sT -O localhost

# Monitor failed login attempts
grep "Failed login attempt" */logs/application.log

# Regular security updates
sudo apt update && sudo apt upgrade -y  # Ubuntu
yum update -y  # CentOS/RHEL
```

### Environment-Specific Configurations
```bash
# Development environment
java -jar target/student-service-1.0.0.jar --spring.profiles.active=dev --logging.level.com.school=DEBUG

# Staging environment
java -jar target/student-service-1.0.0.jar --spring.profiles.active=staging --logging.level.com.school=INFO

# Production environment
java -jar target/student-service-1.0.0.jar --spring.profiles.active=prod --logging.level.com.school=WARN
```

### Automation Scripts
```bash
# Auto-restart script for failed services
#!/bin/bash
services=("api-gateway:8080" "student-service:8081" "course-service:8082" "enrollment-service:8083" "attendance-service:8084")

while true; do
    for service_info in "${services[@]}"; do
        IFS=':' read -r service_dir port <<< "$service_info"
        if ! curl -s --connect-timeout 3 http://localhost:$port/actuator/health > /dev/null; then
            echo "Service $service_dir is down, restarting..."
            ./run-service.sh restart $(echo $service_dir | sed 's/-service//' | sed 's/api-gateway/gateway/')
        fi
    done
    sleep 30
done
```

### Disaster Recovery Plan
1. **Regular backups** of databases and configurations
2. **Documentation** of all custom configurations
3. **Test recovery procedures** regularly
4. **Monitoring alerts** for service failures
5. **Rollback procedures** for failed deployments

### Deployment Checklist
- [ ] Database backed up
- [ ] Configuration files backed up
- [ ] Services stopped gracefully
- [ ] New JAR files deployed
- [ ] Configuration updated if needed
- [ ] Services started in correct order
- [ ] Health checks performed
- [ ] Load testing completed
- [ ] Monitoring verified

---

## Development Mode

### Running with Hot Reload
```bash
# For each service, use Maven Spring Boot plugin
cd student-service
mvn spring-boot:run

cd ../api-gateway
mvn spring-boot:run
```

### Environment Profiles
```bash
# Development profile
java -jar target/student-service-1.0.0.jar --spring.profiles.active=dev

# Production profile
java -jar target/student-service-1.0.0.jar --spring.profiles.active=prod

# Custom profile
java -jar target/student-service-1.0.0.jar --spring.profiles.active=custom
```

---

## Security Configuration

### Default Security
- **API Gateway**: JWT authentication required for most endpoints
- **Student Service**: Basic auth with generated password
- **Default JWT Secret**: `yourSecretKeyForJWTTokenGenerationAndValidation2024School`

### Update Security Settings
Edit `application.properties` in each service:
```properties
# JWT Configuration
jwt.secret=yourNewSecretKey
jwt.expiration=86400000

# Database Security
spring.datasource.username=postgres
spring.datasource.password=yourPassword
```

---

## Monitoring & Health Checks

### Actuator Endpoints
```bash
# Health check
curl http://localhost:8080/actuator/health

# Application info
curl http://localhost:8080/actuator/info

# Metrics
curl http://localhost:8080/actuator/metrics
```

### Service Dependencies
```
API Gateway (8080)
    |
    |-- Student Service (8081)
    |-- Course Service (8082)
    |-- Enrollment Service (8083)
    |-- Attendance Service (8084)
    |
PostgreSQL (5432)
    |
    |-- student_db
    |-- course_db
    |-- enrollment_db
    |-- attendance_db
```

---

## Support

For issues and questions:
1. Check the troubleshooting section above
2. Review application logs
3. Verify all prerequisites are met
4. Ensure all services are running in correct order

**Happy Coding!**
