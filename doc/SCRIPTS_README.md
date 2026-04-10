# Mini School ERP - Scripts Guide

## Available Scripts

### Bash Scripts (Linux/macOS)
```bash
# Build all services
./build-all.sh

# Quick start (build + run all services)
./quick-start.sh

# Run all services
./run-all-services.sh [start|stop|restart|status|logs]

# Run individual services
./run-service.sh [start|stop|restart|status|logs] <service>
```

### PowerShell Scripts (Windows)
```powershell
# Quick start (build + run all services)
.\quick-start.ps1

# Run all services
.\run-all-services.ps1 [start|stop|restart|status|logs]

# Run individual services
.\run-service.ps1 [start|stop|restart|status|logs] <service>
```

## Service Names

| Service Name | Description | Port | Endpoint |
|--------------|-------------|------|----------|
| gateway | API Gateway | 8080 | http://localhost:8080 |
| student | Student Service | 8081 | http://localhost:8081/swagger-ui.html |
| course | Course Service | 8082 | http://localhost:8082/swagger-ui.html |
| enrollment | Enrollment Service | 8083 | http://localhost:8083/swagger-ui.html |
| attendance | Attendance Service | 8084 | http://localhost:8084/swagger-ui.html |

## Quick Start Examples

### Linux/macOS
```bash
# One command to start everything
./quick-start.sh

# Or step by step
./build-all.sh
./run-all-services.sh start

# Check status
./run-all-services.sh status

# View logs
./run-all-services.sh logs student

# Stop all services
./run-all-services.sh stop
```

### Windows
```powershell
# One command to start everything
.\quick-start.ps1

# Or step by step
.\run-all-services.ps1 start

# Check status
.\run-all-services.ps1 status

# View logs
.\run-all-services.ps1 logs student

# Stop all services
.\run-all-services.ps1 stop
```

## Individual Service Management

### Start a specific service
```bash
# Linux/macOS
./run-service.sh start student

# Windows
.\run-service.ps1 start student
```

### Stop a specific service
```bash
# Linux/macOS
./run-service.sh stop student

# Windows
.\run-service.ps1 stop student
```

### Restart a specific service
```bash
# Linux/macOS
./run-service.sh restart student

# Windows
.\run-service.ps1 restart student
```

### Check service status
```bash
# Linux/macOS
./run-service.sh status student
./run-service.sh status  # All services

# Windows
.\run-service.ps1 status student
.\run-service.ps1 status  # All services
```

### View service logs
```bash
# Linux/macOS
./run-service.sh logs student

# Windows
.\run-service.ps1 logs student
```

## Manual Service Start (Development)

If you prefer to start services manually for development:

```bash
# API Gateway
cd api-gateway
java -jar target/api-gateway-1.0.0.jar

# Student Service
cd student-service
java -jar target/student-service-1.0.0.jar

# Course Service
cd course-service
java -jar target/course-service-1.0.0.jar

# Enrollment Service
cd enrollment-service
java -jar target/enrollment-service-1.0.0.jar

# Attendance Service
cd attendance-service
java -jar target/attendance-service-1.0.0.jar
```

## Troubleshooting

### Port Already in Use
```bash
# Linux/macOS
lsof -ti:8080 | xargs kill -9

# Windows
netstat -ano | findstr :8080
taskkill /PID <PID> /F
```

### Service Won't Start
1. Check if JAR file exists: `ls -la target/*.jar`
2. Check logs: `./run-all-services.sh logs <service>`
3. Verify PostgreSQL is running
4. Check if port is available

### Build Failures
```bash
# Clean and rebuild
mvn clean install -DskipTests

# Or clean specific service
cd student-service
mvn clean package -DskipTests
```

### Database Issues
```bash
# Test PostgreSQL connection
psql -U postgres -h localhost

# Check databases
\l

# Create missing databases
CREATE DATABASE student_db;
CREATE DATABASE course_db;
CREATE DATABASE enrollment_db;
CREATE DATABASE attendance_db;
```

## Environment Configuration

### Development Mode
```bash
# Run with dev profile
java -jar target/student-service-1.0.0.jar --spring.profiles.active=dev
```

### Production Mode
```bash
# Run with prod profile
java -jar target/student-service-1.0.0.jar --spring.profiles.active=prod
```

### Custom Configuration
```bash
# Override properties
java -jar target/student-service-1.0.0.jar --server.port=8090 --spring.datasource.url=jdbc:postgresql://localhost:5432/my_db
```

## Monitoring

### Health Checks
```bash
# API Gateway
curl http://localhost:8080/actuator/health

# Student Service
curl http://localhost:8081/actuator/health

# Course Service
curl http://localhost:8082/actuator/health
```

### Service Metrics
```bash
# Get metrics from any service
curl http://localhost:8080/actuator/metrics
curl http://localhost:8081/actuator/metrics
```

## API Testing

### Through API Gateway
```bash
# Get all students
curl http://localhost:8080/api/students

# Create student
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -d '{"firstName":"John","lastName":"Doe","email":"john.doe@example.com","dateOfBirth":"2000-01-01"}'

# Get all courses
curl http://localhost:8080/api/courses

# Get all enrollments
curl http://localhost:8080/api/enrollments
```

### Direct Service Calls
```bash
# Direct to student service
curl http://localhost:8081/students

# Direct to course service
curl http://localhost:8082/courses
```

## Security

### Default Credentials
- **PostgreSQL**: postgres/0000
- **JWT Secret**: yourSecretKeyForJWTTokenGenerationAndValidation2024School

### Update Security
Edit `application.properties` in each service:
```properties
# Database
spring.datasource.username=your_username
spring.datasource.password=your_password

# JWT
jwt.secret=your_new_secret_key
jwt.expiration=86400000
```

## Performance Tips

### JVM Optimization
```bash
# Start with optimized JVM settings
java -Xms512m -Xmx2g -XX:+UseG1GC -XX:+UseStringDeduplication -jar target/student-service-1.0.0.jar
```

### Connection Pooling
```properties
# In application.properties
spring.datasource.hikari.maximum-pool-size=20
spring.datasource.hikari.minimum-idle=5
spring.datasource.hikari.connection-timeout=30000
```

## Docker Alternative (Future Enhancement)

For containerized deployment, you can create a `docker-compose.yml`:

```yaml
version: '3.8'
services:
  postgres:
    image: postgres:13
    environment:
      POSTGRES_PASSWORD: 0000
    ports:
      - "5432:5432"
    volumes:
      - postgres_data:/var/lib/postgresql/data

  api-gateway:
    build: ./api-gateway
    ports:
      - "8080:8080"
    depends_on:
      - postgres

  student-service:
    build: ./student-service
    ports:
      - "8081:8081"
    depends_on:
      - postgres

volumes:
  postgres_data:
```

## Support

For additional help:
1. Check the logs using the scripts provided
2. Verify all prerequisites are met
3. Ensure PostgreSQL is running and databases exist
4. Check if ports are available
5. Review the main RUN_GUIDE.md for detailed instructions

**Happy Coding!**
