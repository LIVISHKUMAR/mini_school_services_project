# Service Management Guide - Mini School ERP

## Prerequisites

1. **Java 17** installed and configured
2. **Maven 3.6+** installed  
3. **PostgreSQL** running on localhost:5432
   - Username: `postgres`
   - Password: `0000`
4. **All services built successfully** (`mvn clean install -DskipTests`)

## Service Ports

| Service | Port | Description |
|---------|------|-------------|
| API Gateway | 8080 | Main entry point, routes to all services |
| Student Service | 8081 | Student management |
| Course Service | 8082 | Course management |
| Enrollment Service | 8083 | Enrollment management |
| Attendance Service | 8084 | Attendance tracking |

---

## Starting All Services

### Method 1: Start All Services (Recommended)

```bash
# Navigate to project root
cd d:\mini-school-erp

# Start all services in background
echo "Starting all microservices..."

# API Gateway
cd api-gateway
start "API Gateway" cmd /k "mvn spring-boot:run"
cd ..

# Student Service  
cd student-service
start "Student Service" cmd /k "mvn spring-boot:run"
cd ..

# Course Service
cd course-service
start "Course Service" cmd /k "mvn spring-boot:run"
cd ..

# Enrollment Service
cd enrollment-service
start "Enrollment Service" cmd /k "mvn spring-boot:run"
cd ..

# Attendance Service
cd attendance-service
start "Attendance Service" cmd /k "mvn spring-boot:run"
cd ..

echo "All services starting... Please wait 2-3 minutes for full startup."
```

### Method 2: Start Services Sequentially

```bash
# 1. Start API Gateway (Port 8080)
cd d:\mini-school-erp\api-gateway
mvn spring-boot:run

# Open NEW terminal for each subsequent service:

# 2. Student Service (Port 8081)
cd d:\mini-school-erp\student-service
mvn spring-boot:run

# 3. Course Service (Port 8082)
cd d:\mini-school-erp\course-service
mvn spring-boot:run

# 4. Enrollment Service (Port 8083)
cd d:\mini-school-erp\enrollment-service
mvn spring-boot:run

# 5. Attendance Service (Port 8084)
cd d:\mini-school-erp\attendance-service
mvn spring-boot:run
```

### Method 3: PowerShell Script (Windows)

Create `start-all-services.ps1`:

```powershell
# Start All Services Script
Write-Host "Starting Mini School ERP Services..." -ForegroundColor Green

$services = @(
    @{Name="API Gateway"; Path="api-gateway"; Port=8080},
    @{Name="Student Service"; Path="student-service"; Port=8081},
    @{Name="Course Service"; Path="course-service"; Port=8082},
    @{Name="Enrollment Service"; Path="enrollment-service"; Port=8083},
    @{Name="Attendance Service"; Path="attendance-service"; Port=8084}
)

foreach ($service in $services) {
    Write-Host "Starting $($service.Name) on port $($service.Port)..." -ForegroundColor Yellow
    Start-Process cmd -ArgumentList "/k", "cd /d $($service.Path) && mvn spring-boot:run"
    Start-Sleep -Seconds 10  # Give each service time to start
}

Write-Host "All services started! Wait 2-3 minutes for full initialization." -ForegroundColor Green
Write-Host "API Gateway: http://localhost:8080" -ForegroundColor Cyan
```

Run it:
```powershell
.\start-all-services.ps1
```

---

## Stopping All Services

### Method 1: Stop All Java Processes (Quick)

```bash
# Windows - Stop all Java processes
taskkill /F /IM java.exe

# Or more specific - stop Spring Boot processes
taskkill /F /IM "spring-boot-app.exe"
```

### Method 2: Stop by Port

```bash
# Windows - Find and kill processes by port
netstat -ano | findstr :8080
netstat -ano | findstr :8081
netstat -ano | findstr :8082
netstat -ano | findstr :8083
netstat -ano | findstr :8084

# Kill specific process (replace PID with actual process ID)
taskkill /F /PID <PID>
```

### Method 3: PowerShell Stop Script

Create `stop-all-services.ps1`:

```powershell
# Stop All Services Script
Write-Host "Stopping Mini School ERP Services..." -ForegroundColor Red

$ports = @(8080, 8081, 8082, 8083, 8084)

foreach ($port in $ports) {
    $process = Get-NetTCPConnection -LocalPort $port -ErrorAction SilentlyContinue
    if ($process) {
        $pid = $process.OwningProcess
        Write-Host "Stopping process on port $port (PID: $pid)..." -ForegroundColor Yellow
        Stop-Process -Id $pid -Force
    }
}

Write-Host "All services stopped!" -ForegroundColor Green
```

Run it:
```powershell
.\stop-all-services.ps1
```

---

## Service Health Check

### Check if Services are Running

```bash
# Check all service endpoints
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # Student Service
curl http://localhost:8082/actuator/health  # Course Service
curl http://localhost:8083/actuator/health  # Enrollment Service
curl http://localhost:8084/actuator/health  # Attendance Service
```

### PowerShell Health Check Script

Create `check-services.ps1`:

```powershell
# Check Service Health
Write-Host "Checking Service Health..." -ForegroundColor Cyan

$services = @(
    @{Name="API Gateway"; Port=8080; Path="/actuator/health"},
    @{Name="Student Service"; Port=8081; Path="/actuator/health"},
    @{Name="Course Service"; Port=8082; Path="/actuator/health"},
    @{Name="Enrollment Service"; Port=8083; Path="/actuator/health"},
    @{Name="Attendance Service"; Port=8084; Path="/actuator/health"}
)

foreach ($service in $services) {
    try {
        $response = Invoke-RestMethod -Uri "http://localhost:$($service.Port)$($service.Path)" -TimeoutSec 5
        $status = $response.status
        Write-Host "[$($service.Name)] $($service.Port): $status" -ForegroundColor Green
    }
    catch {
        Write-Host "[$($service.Name)] $($service.Port): DOWN" -ForegroundColor Red
    }
}
```

---

## Database Setup (If Not Already Done)

```sql
-- Create databases
CREATE DATABASE school_student_db;
CREATE DATABASE school_course_db;
CREATE DATABASE school_enrollment_db;
CREATE DATABASE school_attendance_db;

-- Create user (if needed)
CREATE USER school_user WITH PASSWORD 'school_password';
GRANT ALL PRIVILEGES ON DATABASE school_student_db TO school_user;
GRANT ALL PRIVILEGES ON DATABASE school_course_db TO school_user;
GRANT ALL PRIVILEGES ON DATABASE school_enrollment_db TO school_user;
GRANT ALL PRIVILEGES ON DATABASE school_attendance_db TO school_user;
```

---

## Common Issues & Solutions

### Port Already in Use
```bash
# Find what's using the port
netstat -ano | findstr :8080

# Kill the process
taskkill /F /PID <PID>
```

### Service Not Starting
1. Check if PostgreSQL is running
2. Verify database connections
3. Check service logs for errors
4. Ensure all dependencies are installed

### Memory Issues
```bash
# Increase JVM memory if needed
export JAVA_OPTS="-Xms512m -Xmx1024m"
# Or in Maven:
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xms512m -Xmx1024m"
```

---

## Quick Start Summary

```bash
# 1. Build all services
mvn clean install -DskipTests

# 2. Start PostgreSQL
# Make sure PostgreSQL is running on localhost:5432

# 3. Start all services
cd d:\mini-school-erp
.\start-all-services.ps1

# 4. Wait 2-3 minutes, then check health
.\check-services.ps1

# 5. Access API Gateway
http://localhost:8080

# 6. Stop all services when done
.\stop-all-services.ps1
```

---

## API Endpoints Reference

Once all services are running, you can access:

- **API Gateway**: http://localhost:8080
- **Swagger Docs**: http://localhost:8080/swagger-ui.html
- **Student APIs**: http://localhost:8080/api/students/*
- **Course APIs**: http://localhost:8080/api/courses/*
- **Enrollment APIs**: http://localhost:8080/api/enrollments/*
- **Attendance APIs**: http://localhost:8080/api/attendances/*

All requests should go through the API Gateway at port 8080.
