# Service Management - Mini School ERP

## Quick Start Commands

### Start All Services
```powershell
.\start-all-services.ps1
```

### Stop All Services  
```powershell
.\stop-all-services.ps1
```

### Check Service Health
```powershell
.\check-services.ps1
```

---

## Service Details

| Service | Port | Status | Health Endpoint |
|---------|------|--------|-----------------|
| API Gateway | 8080 | Entry Point | http://localhost:8080/actuator/health |
| Student Service | 8081 | Student Management | http://localhost:8081/actuator/health |
| Course Service | 8082 | Course Management | http://localhost:8082/actuator/health |
| Enrollment Service | 8083 | Enrollment Management | http://localhost:8083/actuator/health |
| Attendance Service | 8084 | Attendance Tracking | http://localhost:8084/actuator/health |

---

## Prerequisites

1. **PostgreSQL** running on localhost:5432
   - Username: `postgres`
   - Password: `0000`
2. **Java 17** installed
3. **Maven 3.6+** installed
4. **All services built**: `mvn clean install -DskipTests`

---

## Startup Sequence

1. **Build Services** (if not already built)
   ```bash
   mvn clean install -DskipTests
   ```

2. **Start PostgreSQL** (ensure it's running)

3. **Start All Services**
   ```powershell
   .\start-all-services.ps1
   ```

4. **Wait 2-3 minutes** for services to initialize

5. **Verify Health**
   ```powershell
   .\check-services.ps1
   ```

---

## Access Points

### Main Entry Points
- **API Gateway**: http://localhost:8080
- **Swagger UI**: http://localhost:8080/swagger-ui.html

### Direct Service Access (for debugging)
- **Student Service**: http://localhost:8081
- **Course Service**: http://localhost:8082  
- **Enrollment Service**: http://localhost:8083
- **Attendance Service**: http://localhost:8084

---

## Stop Procedures

### Clean Stop (Recommended)
```powershell
.\stop-all-services.ps1
```

### Force Stop (if clean stop fails)
```bash
taskkill /F /IM java.exe
```

### Individual Service Stop
```bash
# Find process using port
netstat -ano | findstr :8080

# Kill specific process
taskkill /F /PID <PID>
```

---

## Troubleshooting

### Port Already in Use
```bash
# Find what's using the port
netstat -ano | findstr :8080

# Stop the process
.\stop-all-services.ps1
# OR
taskkill /F /PID <PID>
```

### Service Not Starting
1. **Check PostgreSQL**: Ensure PostgreSQL is running
2. **Check Logs**: Look at service startup logs
3. **Check Port**: Verify port isn't already in use
4. **Rebuild**: `mvn clean install -DskipTests`

### Services Starting Slowly
- **Normal behavior**: Services take 1-2 minutes to fully start
- **Check status**: Run `.\check-services.ps1`
- **Be patient**: Database connections and Spring Boot initialization take time

### Memory Issues
```bash
# Increase JVM memory if needed
mvn spring-boot:run -Dspring-boot.run.jvmArguments="-Xms512m -Xmx1024m"
```

---

## API Usage Examples

### Through API Gateway (Recommended)
```bash
# Get all students
curl http://localhost:8080/api/students

# Get all courses  
curl http://localhost:8080/api/courses

# Get all enrollments
curl http://localhost:8080/api/enrollments

# Get all attendance
curl http://localhost:8080/api/attendances
```

### Direct Service Access (for testing)
```bash
# Student service directly
curl http://localhost:8081/api/students

# Course service directly
curl http://localhost:8082/api/courses
```

---

## Monitoring

### Health Check All Services
```powershell
.\check-services.ps1
```

### Individual Health Checks
```bash
curl http://localhost:8080/actuator/health  # API Gateway
curl http://localhost:8081/actuator/health  # Student Service
curl http://localhost:8082/actuator/health  # Course Service
curl http://localhost:8083/actuator/health  # Enrollment Service
curl http://localhost:8084/actuator/health  # Attendance Service
```

---

## Development Workflow

### Daily Development
```bash
# 1. Start services
.\start-all-services.ps1

# 2. Check health
.\check-services.ps1

# 3. Work with APIs
curl http://localhost:8080/swagger-ui.html

# 4. Stop when done
.\stop-all-services.ps1
```

### Code Changes
```bash
# 1. Stop services
.\stop-all-services.ps1

# 2. Make code changes

# 3. Rebuild
mvn clean install -DskipTests

# 4. Start services
.\start-all-services.ps1
```

---

## Success Checklist

- [ ] PostgreSQL running on localhost:5432
- [ ] All services built: `mvn clean install -DskipTests`
- [ ] Services started: `.\start-all-services.ps1`
- [ ] Health check passes: `.\check-services.ps1`
- [ ] API Gateway accessible: http://localhost:8080
- [ ] Swagger UI loads: http://localhost:8080/swagger-ui.html

---

## Emergency Commands

### If Everything Fails
```bash
# Force stop everything
taskkill /F /IM java.exe

# Clean build
mvn clean install -DskipTests

# Start fresh
.\start-all-services.ps1
```

### Check System Resources
```bash
# Check Java processes
jps -l

# Check port usage
netstat -ano | findstr :808

# Check memory usage
tasklist | findstr java
```

---

**Remember**: Always use the API Gateway (port 8080) for production access. Direct service ports are for development and debugging only.
