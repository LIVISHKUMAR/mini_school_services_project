package com.school.gateway.controller;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.HashMap;
import java.util.Map;

@RestController
public class FallbackController {

    @RequestMapping("/fallback/students")
    public ResponseEntity<Map<String, Object>> studentServiceFallback() {
        return getFallbackResponse("Student Service is currently unavailable. Please try again later.");
    }

    @RequestMapping("/fallback/courses")
    public ResponseEntity<Map<String, Object>> courseServiceFallback() {
        return getFallbackResponse("Course Service is currently unavailable. Please try again later.");
    }

    @RequestMapping("/fallback/enrollments")
    public ResponseEntity<Map<String, Object>> enrollmentServiceFallback() {
        return getFallbackResponse("Enrollment Service is currently unavailable. Please try again later.");
    }

    @RequestMapping("/fallback/attendances")
    public ResponseEntity<Map<String, Object>> attendanceServiceFallback() {
        return getFallbackResponse("Attendance Service is currently unavailable. Please try again later.");
    }

    @RequestMapping("/fallback/auth")
    public ResponseEntity<Map<String, Object>> authServiceFallback() {
        return getFallbackResponse("Authentication Service is currently unavailable. Please try again later.");
    }

    private ResponseEntity<Map<String, Object>> getFallbackResponse(String message) {
        Map<String, Object> response = new HashMap<>();
        response.put("success", false);
        response.put("message", message);
        response.put("timestamp", System.currentTimeMillis());
        response.put("status", HttpStatus.SERVICE_UNAVAILABLE.value());

        return ResponseEntity.status(HttpStatus.SERVICE_UNAVAILABLE).body(response);
    }
}