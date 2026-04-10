package com.school.attendance;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cache.annotation.EnableCaching;
import org.springframework.cloud.openfeign.EnableFeignClients;

@SpringBootApplication
@EnableFeignClients
@EnableCaching
public class AttendanceServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AttendanceServiceApplication.class, args);
        System.out.println("Attendance Service started successfully on port 8084");
        System.out.println("Swagger UI: http://localhost:8084/swagger-ui.html");
        System.out.println("\n=== BUSINESS RULES ENFORCED ===");
        System.out.println("1. Once attendance is marked, it cannot be modified or overwritten");
        System.out.println("2. Student must be enrolled in course before marking attendance");
        System.out.println("3. Only STAFF can mark attendance");
        System.out.println("4. Duplicate attendance attempts return 409 Conflict");
        System.out.println("================================\n");
    }
}