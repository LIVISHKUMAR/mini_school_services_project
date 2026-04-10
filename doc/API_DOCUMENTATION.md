# API Documentation - Mini School ERP

All requests should be made through the **API Gateway** at `http://localhost:8080` unless specified for debugging.

---

## Authentication Headers

Most endpoints require authentication headers:
```bash
# Required headers for protected endpoints
-H "X-User-Role: ADMIN"  # or STAFF
-H "X-User-Id: 1"
-H "Authorization: Bearer <JWT_TOKEN>"
```

---

## Authentication APIs

### Login
```bash
curl -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{
    "username": "admin",
    "password": "admin123"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Login successful",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGUiOiJBRE1JTiIsInVzZXJJZCI6MSwiaWF0IjoxNjc1NjQzNjAwLCJleHAiOjE2NzU3MzAwMDJ9.signature",
    "username": "admin",
    "role": "ADMIN",
    "userId": 1,
    "expiresIn": 86400000
  },
  "timestamp": "2026-04-08T10:00:00"
}
```

### Validate Token
```bash
curl -X POST http://localhost:8080/api/auth/validate \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Response:**
```json
{
  "success": true,
  "message": "Token is valid",
  "data": {
    "username": "admin",
    "role": "ADMIN",
    "userId": 1
  },
  "timestamp": "2026-04-08T10:01:00"
}
```

### Refresh Token
```bash
curl -X POST http://localhost:8080/api/auth/refresh \
  -H "Authorization: Bearer <JWT_TOKEN>"
```

**Response:**
```json
{
  "success": true,
  "message": "Token refreshed successfully",
  "data": {
    "token": "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJhZG1pbiIsInJvbGUiOiJBRE1JTiIsInVzZXJJZCI6MSwiaWF0IjoxNjc1NjQzNjAwLCJleHAiOjE2NzU3MzAwMDJ9.new_signature",
    "username": "admin",
    "role": "ADMIN",
    "userId": 1,
    "expiresIn": 86400000
  },
  "timestamp": "2026-04-08T10:02:00"
}
```

### Available Test Users
| Username | Password | Role |
|----------|----------|------|
| admin | admin123 | ADMIN |
| staff | staff123 | STAFF |
| student | student123 | STUDENT |

---

## Student Service APIs

### Create Student
```bash
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1" \
  -d '{
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@school.com",
    "phone": "1234567890",
    "dateOfBirth": "2000-01-15",
    "address": "123 Main St, City, State",
    "isActive": true
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Student created successfully",
  "data": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@school.com",
    "phone": "1234567890",
    "dateOfBirth": "2000-01-15",
    "address": "123 Main St, City, State",
    "isActive": true,
    "createdAt": "2026-04-08T10:30:00",
    "updatedAt": "2026-04-08T10:30:00"
  },
  "timestamp": "2026-04-08T10:30:00"
}
```

### Get All Students
```bash
curl -X GET "http://localhost:8080/api/students?page=0&size=10&sort=firstName,asc" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Students retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "firstName": "John",
        "lastName": "Doe",
        "email": "john.doe@school.com",
        "phone": "1234567890",
        "dateOfBirth": "2000-01-15",
        "address": "123 Main St, City, State",
        "isActive": true,
        "createdAt": "2026-04-08T10:30:00",
        "updatedAt": "2026-04-08T10:30:00"
      }
    ],
    "pageable": {
      "page": 0,
      "size": 10,
      "sort": "firstName,ASC"
    },
    "totalElements": 1,
    "totalPages": 1
  },
  "timestamp": "2026-04-08T10:31:00"
}
```

### Get Student by ID
```bash
curl -X GET http://localhost:8080/api/students/1 \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Student retrieved successfully",
  "data": {
    "id": 1,
    "firstName": "John",
    "lastName": "Doe",
    "email": "john.doe@school.com",
    "phone": "1234567890",
    "dateOfBirth": "2000-01-15",
    "address": "123 Main St, City, State",
    "isActive": true,
    "createdAt": "2026-04-08T10:30:00",
    "updatedAt": "2026-04-08T10:30:00"
  },
  "timestamp": "2026-04-08T10:32:00"
}
```

### Update Student
```bash
curl -X PUT http://localhost:8080/api/students/1 \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1" \
  -d '{
    "firstName": "John",
    "lastName": "Smith",
    "email": "john.smith@school.com",
    "phone": "1234567890",
    "dateOfBirth": "2000-01-15",
    "address": "456 Oak Ave, City, State",
    "isActive": true
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Student updated successfully",
  "data": {
    "id": 1,
    "firstName": "John",
    "lastName": "Smith",
    "email": "john.smith@school.com",
    "phone": "1234567890",
    "dateOfBirth": "2000-01-15",
    "address": "456 Oak Ave, City, State",
    "isActive": true,
    "createdAt": "2026-04-08T10:30:00",
    "updatedAt": "2026-04-08T10:35:00"
  },
  "timestamp": "2026-04-08T10:35:00"
}
```

### Delete Student
```bash
curl -X DELETE http://localhost:8080/api/students/1 \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Student deleted successfully",
  "data": null,
  "timestamp": "2026-04-08T10:36:00"
}
```

---

## Course Service APIs

### Create Course
```bash
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1" \
  -d '{
    "courseCode": "CS101",
    "courseName": "Introduction to Computer Science",
    "description": "Basic concepts of computer science and programming",
    "credits": 3,
    "maxCapacity": 30,
    "startDate": "2026-09-01",
    "endDate": "2026-12-15",
    "instructorId": 1,
    "department": "Computer Science",
    "isActive": true
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Course created successfully",
  "data": {
    "id": 1,
    "courseCode": "CS101",
    "courseName": "Introduction to Computer Science",
    "description": "Basic concepts of computer science and programming",
    "credits": 3,
    "maxCapacity": 30,
    "currentEnrollment": 0,
    "availableSeats": 30,
    "startDate": "2026-09-01",
    "endDate": "2026-12-15",
    "instructorId": 1,
    "department": "Computer Science",
    "status": "ACTIVE",
    "isActive": true,
    "createdAt": "2026-04-08T10:40:00",
    "updatedAt": "2026-04-08T10:40:00"
  },
  "timestamp": "2026-04-08T10:40:00"
}
```

### Get All Courses
```bash
curl -X GET "http://localhost:8080/api/courses?page=0&size=10&sort=courseName,asc" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Courses retrieved successfully",
  "data": {
    "content": [
      {
        "id": 1,
        "courseCode": "CS101",
        "courseName": "Introduction to Computer Science",
        "description": "Basic concepts of computer science and programming",
        "credits": 3,
        "maxCapacity": 30,
        "currentEnrollment": 0,
        "availableSeats": 30,
        "startDate": "2026-09-01",
        "endDate": "2026-12-15",
        "instructorId": 1,
        "department": "Computer Science",
        "status": "ACTIVE",
        "isActive": true,
        "createdAt": "2026-04-08T10:40:00",
        "updatedAt": "2026-04-08T10:40:00"
      }
    ],
    "pageable": {
      "page": 0,
      "size": 10,
      "sort": "courseName,ASC"
    },
    "totalElements": 1,
    "totalPages": 1
  },
  "timestamp": "2026-04-08T10:41:00"
}
```

### Get Course by ID
```bash
curl -X GET http://localhost:8080/api/courses/1 \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Course retrieved successfully",
  "data": {
    "id": 1,
    "courseCode": "CS101",
    "courseName": "Introduction to Computer Science",
    "description": "Basic concepts of computer science and programming",
    "credits": 3,
    "maxCapacity": 30,
    "currentEnrollment": 0,
    "availableSeats": 30,
    "startDate": "2026-09-01",
    "endDate": "2026-12-15",
    "instructorId": 1,
    "department": "Computer Science",
    "status": "ACTIVE",
    "isActive": true,
    "createdAt": "2026-04-08T10:40:00",
    "updatedAt": "2026-04-08T10:40:00"
  },
  "timestamp": "2026-04-08T10:42:00"
}
```

### Check Course Availability
```bash
curl -X GET http://localhost:8080/api/courses/1/available-seats \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Course availability checked successfully",
  "data": {
    "courseId": 1,
    "courseName": "Introduction to Computer Science",
    "maxCapacity": 30,
    "currentEnrollment": 0,
    "availableSeats": 30,
    "hasAvailableSeats": true
  },
  "timestamp": "2026-04-08T10:43:00"
}
```

---

## Enrollment Service APIs

### Enroll Student in Course
```bash
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1" \
  -d '{
    "studentId": 1,
    "courseId": 1,
    "enrollmentDate": "2026-04-08",
    "remarks": "Regular enrollment"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Student enrolled successfully",
  "data": {
    "id": 1,
    "studentId": 1,
    "courseId": 1,
    "studentName": "John Doe",
    "studentEmail": "john.doe@school.com",
    "courseName": "Introduction to Computer Science",
    "courseCode": "CS101",
    "enrollmentDate": "2026-04-08",
    "status": "ACTIVE",
    "dropDate": null,
    "grade": null,
    "gradePoints": null,
    "completionDate": null,
    "remarks": "Regular enrollment",
    "enrolledBy": 1,
    "createdAt": "2026-04-08T10:50:00",
    "updatedAt": "2026-04-08T10:50:00"
  },
  "timestamp": "2026-04-08T10:50:00"
}
```

### Get Enrollments by Student
```bash
curl -X GET "http://localhost:8080/api/enrollments/student/1?page=0&size=10" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Enrollments retrieved successfully",
  "data": [
    {
      "id": 1,
      "studentId": 1,
      "courseId": 1,
      "studentName": "John Doe",
      "studentEmail": "john.doe@school.com",
      "courseName": "Introduction to Computer Science",
      "courseCode": "CS101",
      "enrollmentDate": "2026-04-08",
      "status": "ACTIVE",
      "dropDate": null,
      "grade": null,
      "gradePoints": null,
      "completionDate": null,
      "remarks": "Regular enrollment",
      "enrolledBy": 1,
      "createdAt": "2026-04-08T10:50:00",
      "updatedAt": "2026-04-08T10:50:00"
    }
  ],
  "timestamp": "2026-04-08T10:51:00"
}
```

### Get Enrollments by Course
```bash
curl -X GET "http://localhost:8080/api/enrollments/course/1?page=0&size=10" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Enrollments retrieved successfully",
  "data": [
    {
      "id": 1,
      "studentId": 1,
      "courseId": 1,
      "studentName": "John Doe",
      "studentEmail": "john.doe@school.com",
      "courseName": "Introduction to Computer Science",
      "courseCode": "CS101",
      "enrollmentDate": "2026-04-08",
      "status": "ACTIVE",
      "dropDate": null,
      "grade": null,
      "gradePoints": null,
      "completionDate": null,
      "remarks": "Regular enrollment",
      "enrolledBy": 1,
      "createdAt": "2026-04-08T10:50:00",
      "updatedAt": "2026-04-08T10:50:00"
    }
  ],
  "timestamp": "2026-04-08T10:52:00"
}
```

### Drop Enrollment
```bash
curl -X PATCH http://localhost:8080/api/enrollments/1/drop \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Enrollment dropped successfully",
  "data": {
    "id": 1,
    "studentId": 1,
    "courseId": 1,
    "studentName": "John Doe",
    "studentEmail": "john.doe@school.com",
    "courseName": "Introduction to Computer Science",
    "courseCode": "CS101",
    "enrollmentDate": "2026-04-08",
    "status": "DROPPED",
    "dropDate": "2026-04-08",
    "grade": null,
    "gradePoints": null,
    "completionDate": null,
    "remarks": "Regular enrollment",
    "enrolledBy": 1,
    "createdAt": "2026-04-08T10:50:00",
    "updatedAt": "2026-04-08T10:55:00"
  },
  "timestamp": "2026-04-08T10:55:00"
}
```

### Complete Enrollment with Grade
```bash
curl -X PATCH "http://localhost:8080/api/enrollments/1/complete?grade=A&gradePoints=4.0" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Enrollment completed successfully",
  "data": {
    "id": 1,
    "studentId": 1,
    "courseId": 1,
    "studentName": "John Doe",
    "studentEmail": "john.doe@school.com",
    "courseName": "Introduction to Computer Science",
    "courseCode": "CS101",
    "enrollmentDate": "2026-04-08",
    "status": "COMPLETED",
    "dropDate": null,
    "grade": "A",
    "gradePoints": 4.0,
    "completionDate": "2026-04-08",
    "remarks": "Regular enrollment",
    "enrolledBy": 1,
    "createdAt": "2026-04-08T10:50:00",
    "updatedAt": "2026-04-08T10:56:00"
  },
  "timestamp": "2026-04-08T10:56:00"
}
```

---

## Attendance Service APIs

### Mark Attendance
```bash
curl -X POST http://localhost:8080/api/attendances \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: STAFF" \
  -H "X-User-Id: 1" \
  -d '{
    "studentId": 1,
    "courseId": 1,
    "attendanceDate": "2026-04-08",
    "status": "PRESENT",
    "remarks": "On time"
  }'
```

**Response:**
```json
{
  "success": true,
  "message": "Attendance marked successfully",
  "data": {
    "id": 1,
    "studentId": 1,
    "courseId": 1,
    "studentName": "John Doe",
    "studentEmail": "john.doe@school.com",
    "attendanceDate": "2026-04-08",
    "status": "PRESENT",
    "markedBy": 1,
    "markedByName": "Admin User",
    "remarks": "On time",
    "checkInTime": "2026-04-08T09:00:00",
    "checkOutTime": null,
    "createdAt": "2026-04-08T09:00:00"
  },
  "timestamp": "2026-04-08T09:00:00"
}
```

### Get Attendance by Student
```bash
curl -X GET http://localhost:8080/api/attendances/student/1 \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Attendance records retrieved successfully",
  "data": [
    {
      "id": 1,
      "studentId": 1,
      "courseId": 1,
      "studentName": "John Doe",
      "studentEmail": "john.doe@school.com",
      "attendanceDate": "2026-04-08",
      "status": "PRESENT",
      "markedBy": 1,
      "markedByName": "Admin User",
      "remarks": "On time",
      "checkInTime": "2026-04-08T09:00:00",
      "checkOutTime": null,
      "createdAt": "2026-04-08T09:00:00"
    }
  ],
  "timestamp": "2026-04-08T09:05:00"
}
```

### Get Attendance by Course and Date
```bash
curl -X GET "http://localhost:8080/api/attendances/course/1/date/2026-04-08?page=0&size=10" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Attendance records retrieved successfully",
  "data": [
    {
      "id": 1,
      "studentId": 1,
      "courseId": 1,
      "studentName": "John Doe",
      "studentEmail": "john.doe@school.com",
      "attendanceDate": "2026-04-08",
      "status": "PRESENT",
      "markedBy": 1,
      "markedByName": "Admin User",
      "remarks": "On time",
      "checkInTime": "2026-04-08T09:00:00",
      "checkOutTime": null,
      "createdAt": "2026-04-08T09:00:00"
    }
  ],
  "timestamp": "2026-04-08T09:10:00"
}
```

### Get Student Attendance Report
```bash
curl -X GET http://localhost:8080/api/attendances/report/student/1/course/1 \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Report generated successfully",
  "data": {
    "studentId": 1,
    "studentName": "John Doe",
    "studentEmail": "john.doe@school.com",
    "courseId": 1,
    "courseName": "Introduction to Computer Science",
    "totalClasses": 10,
    "presentCount": 8,
    "absentCount": 1,
    "lateCount": 1,
    "attendancePercentage": 80.0
  },
  "timestamp": "2026-04-08T09:15:00"
}
```

### Check if Attendance Marked
```bash
curl -X GET "http://localhost:8080/api/attendances/check?studentId=1&courseId=1&date=2026-04-08" \
  -H "Authorization: Bearer <JWT_TOKEN>" \
  -H "X-User-Role: STAFF" \
  -H "X-User-Id: 1"
```

**Response:**
```json
{
  "success": true,
  "message": "Attendance check completed",
  "data": true,
  "timestamp": "2026-04-08T09:20:00"
}
```

---

## Common Error Responses

### Unauthorized Access
```json
{
  "success": false,
  "message": "Unauthorized access",
  "error": "Only ADMIN and STAFF can access this resource",
  "timestamp": "2026-04-08T10:00:00"
}
```

### Validation Error
```json
{
  "success": false,
  "message": "Validation failed",
  "errors": {
    "email": "Email is required",
    "firstName": "First name is required"
  },
  "timestamp": "2026-04-08T10:00:00"
}
```

### Resource Not Found
```json
{
  "success": false,
  "message": "Student not found with id: 999",
  "error": "Resource not found",
  "timestamp": "2026-04-08T10:00:00"
}
```

### Service Unavailable
```json
{
  "success": false,
  "message": "Service temporarily unavailable",
  "error": "Course Service is currently unavailable. Please try again later.",
  "timestamp": "2026-04-08T10:00:00"
}
```

---

## Testing Workflow

### Complete Student Lifecycle
```bash
# 1. Login to get JWT token
TOKEN=$(curl -s -X POST http://localhost:8080/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"username":"admin","password":"admin123"}' | \
  jq -r '.data.token')

# 2. Create student
curl -X POST http://localhost:8080/api/students \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1" \
  -d '{"firstName":"John","lastName":"Doe","email":"john.doe@school.com","phone":"1234567890","dateOfBirth":"2000-01-15","address":"123 Main St","isActive":true}'

# 3. Create course
curl -X POST http://localhost:8080/api/courses \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1" \
  -d '{"courseCode":"CS101","courseName":"Introduction to Computer Science","description":"Basic CS concepts","credits":3,"maxCapacity":30,"startDate":"2026-09-01","endDate":"2026-12-15","instructorId":1,"department":"Computer Science","isActive":true}'

# 4. Enroll student
curl -X POST http://localhost:8080/api/enrollments \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-User-Role: ADMIN" \
  -H "X-User-Id: 1" \
  -d '{"studentId":1,"courseId":1,"enrollmentDate":"2026-04-08","remarks":"Regular enrollment"}'

# 5. Mark attendance
curl -X POST http://localhost:8080/api/attendances \
  -H "Content-Type: application/json" \
  -H "Authorization: Bearer $TOKEN" \
  -H "X-User-Role: STAFF" \
  -H "X-User-Id: 1" \
  -d '{"studentId":1,"courseId":1,"attendanceDate":"2026-04-08","status":"PRESENT","remarks":"On time"}'
```

---

## Direct Service Access (Debugging Only)

For debugging, you can access services directly:

```bash
# Student Service Direct
curl -X GET http://localhost:8081/api/students

# Course Service Direct  
curl -X GET http://localhost:8082/api/courses

# Enrollment Service Direct
curl -X GET http://localhost:8083/api/enrollments

# Attendance Service Direct
curl -X GET http://localhost:8084/api/attendances
```

**Note**: Always use the API Gateway (port 8080) for production use. Direct access is only for development and debugging.

---

## Health Check Endpoints

```bash
# API Gateway Health
curl -X GET http://localhost:8080/actuator/health

# Individual Service Health
curl -X GET http://localhost:8081/actuator/health  # Student Service
curl -X GET http://localhost:8082/actuator/health  # Course Service
curl -X GET http://localhost:8083/actuator/health  # Enrollment Service
curl -X GET http://localhost:8084/actuator/health  # Attendance Service
```

**Health Response:**
```json
{
  "status": "UP",
  "components": {
    "db": {
      "status": "UP",
      "details": {
        "database": "PostgreSQL",
        "validationQuery": "isValid()"
      }
    },
    "diskSpace": {
      "status": "UP",
      "details": {
        "total": 250685575168,
        "free": 125342787584,
        "threshold": 10485760,
        "path": "C:\\."
      }
    },
    "ping": {
      "status": "UP"
    }
  }
}
```
