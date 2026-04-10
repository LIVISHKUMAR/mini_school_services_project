# Quick Start Guide - Mini School ERP

## One-Command Start & Stop

### Start All Services
```powershell
.\start-all-services.ps1
```

### Stop All Services  
```powershell
.\stop-all-services.ps1
```

### Check Service Status
```powershell
.\check-services.ps1
```

---

## Manual Start (If Scripts Don't Work)

### 1. Build All Services
```bash
mvn clean install -DskipTests
```

### 2. Start Services in Order
```bash
# Open separate terminal for each service:

# Terminal 1 - API Gateway (Port 8080)
cd api-gateway
mvn spring-boot:run

# Terminal 2 - Student Service (Port 8081)
cd student-service  
mvn spring-boot:run

# Terminal 3 - Course Service (Port 8082)
cd course-service
mvn spring-boot:run

# Terminal 4 - Enrollment Service (Port 8083)
cd enrollment-service
mvn spring-boot:run

# Terminal 5 - Attendance Service (Port 8084)
cd attendance-service
mvn spring-boot:run
```

---

## Access Points

Once services are running:

- **API Gateway**: http://localhost:8080
- **Swagger Documentation**: http://localhost:8080/swagger-ui.html
- **Health Check**: http://localhost:8080/actuator/health

---

## Quick Stop

### Force Stop All Java Processes
```bash
taskkill /F /IM java.exe
```

### Stop by Port
```bash
netstat -ano | findstr :8080
taskkill /F /PID <PID>
```

---

## Troubleshooting

### Port Already in Use
```bash
# Find what's using port 8080
netstat -ano | findstr :8080

# Kill it
taskkill /F /PID <PID>
```

### Service Not Starting
1. Check PostgreSQL is running
2. Verify database connections
3. Check service logs

### Services Taking Too Long
- Wait 2-3 minutes for full startup
- Run `.\check-services.ps1` to verify status

---

## Database Required

Make sure PostgreSQL is running on localhost:5432 with:
- Username: `postgres`
- Password: `0000`

---

## Success Indicators

All services running when:
- `.\check-services.ps1` shows "All services are running!"
- API Gateway responds at http://localhost:8080
- Swagger UI loads at http://localhost:8080/swagger-ui.html
