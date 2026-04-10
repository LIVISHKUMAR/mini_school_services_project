# Mini School ERP System

A comprehensive School Management ERP system built with Spring Boot microservices architecture.

## 🏗️ Architecture Overview

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   API Gateway   │    │  Student Service│    │  Course Service │    │Enrollment Service│
│   (Port 8080)  │    │   (Port 8081)  │    │   (Port 8082)  │    │   (Port 8083)  │
│                 │    │                 │    │                 │    │                 │
│ - JWT Auth      │    │ - Student Mgmt  │    │ - Course Mgmt   │    │ - Enrollment Mgmt│
│ - CORS Config   │    │ - PostgreSQL     │    │ - PostgreSQL     │    │ - PostgreSQL     │
│ - Routing       │    │ - Validation    │    │ - Caching       │    │ - Validation    │
└─────────────────┘    └─────────────────┘    └─────────────────┘    └─────────────────┘
                                                                 ┌─────────────────┐
                                                                 │Attendance Service│
                                                                 │   (Port 8084)  │
                                                                 │ - Attendance Mgmt│
                                                                 │ - PostgreSQL     │
                                                                 │ - Validation    │
                                                                 └─────────────────┘
```

## 🚀 Quick Start

### Prerequisites
- **Java 17+**
- **Maven 3.6+**
- **PostgreSQL 13+**
- **Redis Server** (optional, for caching)

### Database Setup
```sql
-- Create databases
CREATE DATABASE student_db;
CREATE DATABASE course_db;
CREATE DATABASE enrollment_db;
CREATE DATABASE attendance_db;

-- Create user (optional)
CREATE USER school_user WITH PASSWORD 'your_password';
GRANT ALL PRIVILEGES ON DATABASE student_db TO school_user;
GRANT ALL PRIVILEGES ON DATABASE course_db TO school_user;
GRANT ALL PRIVILEGES ON DATABASE enrollment_db TO school_user;
GRANT ALL PRIVILEGES ON DATABASE attendance_db TO school_user;
```

### Service Startup Order
1. **Start PostgreSQL** and Redis (if using)
2. **Start Common Library** (if building separately)
3. **Start Microservices** in order:
   ```bash
   # Terminal 1 - API Gateway
   cd api-gateway && mvn spring-boot:run
   
   # Terminal 2 - Student Service  
   cd student-service && mvn spring-boot:run
   
   # Terminal 3 - Course Service
   cd course-service && mvn spring-boot:run
   
   # Terminal 4 - Enrollment Service
   cd enrollment-service && mvn spring-boot:run
   
   # Terminal 5 - Attendance Service
   cd attendance-service && mvn spring-boot:run
   ```

## 🔐 Authentication

### Default Users
| Username | Password | Role    |
|----------|----------|---------|
| admin    | admin123 | ADMIN   |
| staff    | staff123 | STAFF   |
| student  | student123| STUDENT |

### JWT Token Usage
```bash
# 1. Login to get token
curl -X POST "http://localhost:8080/api/auth/login" \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}'

# 2. Use token in subsequent requests
curl -X GET "http://localhost:8080/api/students" \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

## 📚 API Documentation

- **Swagger UI**: http://localhost:8080/swagger-ui.html
- **API Docs**: http://localhost:8080/v3/api-docs
- **Detailed API Documentation**: See `doc/API_DOCUMENTATION.md`

## 🔧 Configuration

### Environment Variables
```bash
# Database Configuration
DB_HOST=localhost
DB_PORT=5432
DB_NAME=student_db
DB_USER=postgres
DB_PASSWORD=0000

# JWT Configuration
JWT_SECRET=yourSecretKeyForJWTTokenGenerationAndValidation2024School
JWT_EXPIRATION=86400000

# Redis Configuration (optional)
REDIS_HOST=localhost
REDIS_PORT=6379
```

### Service Ports
| Service          | Port | Health Check |
|------------------|-------|--------------|
| API Gateway      | 8080  | `/actuator/health` |
| Student Service   | 8081  | `/actuator/health` |
| Course Service   | 8082  | `/actuator/health` |
| Enrollment Service| 8083  | `/actuator/health` |
| Attendance Service| 8084  | `/actuator/health` |

## 🚦 Production Deployment

### Docker Deployment (Recommended)
```bash
# Build all services
mvn clean package -DskipTests

# Run with Docker Compose
docker-compose up -d
```

### Manual Deployment
1. **Build JAR files**:
   ```bash
   mvn clean package -DskipTests
   ```

2. **Configure Production Properties**:
   ```properties
   # application-prod.properties
   server.port=8080
   spring.datasource.url=jdbc:postgresql://prod-db:5432/student_db
   spring.datasource.username=${DB_USER}
   spring.datasource.password=${DB_PASSWORD}
   logging.level.com.school=WARN
   ```

3. **Start Services**:
   ```bash
   java -jar -Dspring.profiles.active=prod api-gateway.jar
   java -jar -Dspring.profiles.active=prod student-service.jar
   # ... etc
   ```

## 🔍 Monitoring & Health Checks

### Actuator Endpoints
- **Health**: `/actuator/health`
- **Info**: `/actuator/info`
- **Metrics**: `/actuator/metrics`
- **Environment**: `/actuator/env`

### Log Configuration
```properties
# Production logging
logging.level.com.school=WARN
logging.level.org.springframework=WARN
logging.level.org.hibernate=WARN
logging.file.name=/var/log/school-erp/application.log
logging.pattern.file=%d{yyyy-MM-dd HH:mm:ss} [%thread] %-5level %logger{36} - %msg%n
```

## 🛠️ Development

### Git Workflow
```bash
# Clone repository
git clone <repository-url>
cd mini-school-erp

# Create feature branch
git checkout -b feature/new-feature

# Make changes
# ... develop ...

# Commit changes
git add .
git commit -m "feat: add new feature"

# Push changes
git push origin feature/new-feature
```

### Code Quality
- **Follow Java Code Conventions**
- **Write Unit Tests** (target >80% coverage)
- **Use Lombok** for boilerplate reduction
- **Document APIs** with Swagger annotations

## 🔒 Security Considerations

### Production Security
1. **Change Default Passwords** before deployment
2. **Use Environment Variables** for sensitive data
3. **Enable HTTPS** in production
4. **Configure Firewall** to only allow necessary ports
5. **Regular Security Updates** for dependencies

### CORS Configuration
- **Allowed Origins**: Configure specific domains in production
- **Credentials**: Only enable if absolutely necessary
- **Headers**: Restrict to required headers only

## 🐛 Troubleshooting

### Common Issues
1. **Port Conflicts**: Check if ports 8080-8084 are available
2. **Database Connection**: Verify PostgreSQL is running and accessible
3. **JWT Issues**: Check clock synchronization between services
4. **Memory Issues**: Increase JVM heap size with `-Xmx2g`

### Health Check Script
```bash
#!/bin/bash
services=("8080" "8081" "8082" "8083" "8084")
for port in "${services[@]}"; do
    if curl -f http://localhost:$port/actuator/health > /dev/null 2>&1; then
        echo "✅ Service on port $port is healthy"
    else
        echo "❌ Service on port $port is down"
    fi
done
```

## 📞 Support

### Logs Location
- **Development**: `logs/` directory in each service
- **Production**: `/var/log/school-erp/`

### Important Files
- **API Documentation**: `doc/API_DOCUMENTATION.md`
- **Database Schema**: `doc/DATABASE_SCHEMA.md`
- **Deployment Guide**: `doc/DEPLOYMENT.md`

---

**Version**: 1.0.0  
**Last Updated**: 2025-04-08  
**Maintainer**: School ERP Development Team
