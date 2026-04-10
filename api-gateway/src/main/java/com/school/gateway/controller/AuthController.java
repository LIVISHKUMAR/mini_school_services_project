package com.school.gateway.controller;

import com.school.common.dto.request.LoginRequest;
import com.school.common.dto.response.LoginResponse;
import com.school.gateway.util.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = {"http://localhost:3000", "http://localhost:8080", "http://127.0.0.1:3000", "http://127.0.0.1:8080"}, allowCredentials = "true")
public class AuthController {

    private final JwtUtil jwtUtil;

    // Mock user database for demonstration
    private static final Map<String, Map<String, Object>> users = new HashMap<>();
    
    static {
        // Mock users - in real implementation, this would come from database
        Map<String, Object> adminUser = new HashMap<>();
        adminUser.put("password", "admin123");
        adminUser.put("role", "ADMIN");
        adminUser.put("userId", 1L);
        users.put("admin", adminUser);
        
        Map<String, Object> staffUser = new HashMap<>();
        staffUser.put("password", "staff123");
        staffUser.put("role", "STAFF");
        staffUser.put("userId", 2L);
        users.put("staff", staffUser);
        
        Map<String, Object> studentUser = new HashMap<>();
        studentUser.put("password", "student123");
        studentUser.put("role", "STUDENT");
        studentUser.put("userId", 3L);
        users.put("student", studentUser);
    }

    public AuthController(JwtUtil jwtUtil) {
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest loginRequest) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            // Validate credentials
            Map<String, Object> user = users.get(loginRequest.getUsername());
            
            if (user == null || !user.get("password").equals(loginRequest.getPassword())) {
                response.put("success", false);
                response.put("message", "Invalid username or password");
                response.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            // Generate JWT token
            String token = jwtUtil.generateToken(
                loginRequest.getUsername(),
                (String) user.get("role"),
                (Long) user.get("userId")
            );
            
            // Create login response
            LoginResponse loginResponse = new LoginResponse();
            loginResponse.setToken(token);
            loginResponse.setUsername(loginRequest.getUsername());
            loginResponse.setRole((String) user.get("role"));
            loginResponse.setUserId((Long) user.get("userId"));
            loginResponse.setExpiresIn(86400000L); // 24 hours
            
            response.put("success", true);
            response.put("message", "Login successful");
            response.put("data", loginResponse);
            response.put("timestamp", System.currentTimeMillis());
            
            return ResponseEntity.ok(response);
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Login failed: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/validate")
    public ResponseEntity<Map<String, Object>> validateToken(@RequestHeader("Authorization") String authHeader) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.put("success", false);
                response.put("message", "Invalid authorization header");
                response.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            String token = authHeader.substring(7);
            
            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                String role = jwtUtil.extractRole(token);
                Long userId = jwtUtil.extractUserId(token);
                
                Map<String, Object> userData = new HashMap<>();
                userData.put("username", username);
                userData.put("role", role);
                userData.put("userId", userId);
                
                response.put("success", true);
                response.put("message", "Token is valid");
                response.put("data", userData);
                response.put("timestamp", System.currentTimeMillis());
                
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Invalid or expired token");
                response.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Token validation failed: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refreshToken(@RequestHeader("Authorization") String authHeader) {
        Map<String, Object> response = new HashMap<>();
        
        try {
            if (authHeader == null || !authHeader.startsWith("Bearer ")) {
                response.put("success", false);
                response.put("message", "Invalid authorization header");
                response.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
            String token = authHeader.substring(7);
            
            if (jwtUtil.validateToken(token)) {
                String username = jwtUtil.extractUsername(token);
                String role = jwtUtil.extractRole(token);
                Long userId = jwtUtil.extractUserId(token);
                
                // Generate new token
                String newToken = jwtUtil.generateToken(username, role, userId);
                
                LoginResponse loginResponse = new LoginResponse();
                loginResponse.setToken(newToken);
                loginResponse.setUsername(username);
                loginResponse.setRole(role);
                loginResponse.setUserId(userId);
                loginResponse.setExpiresIn(86400000L); // 24 hours
                
                response.put("success", true);
                response.put("message", "Token refreshed successfully");
                response.put("data", loginResponse);
                response.put("timestamp", System.currentTimeMillis());
                
                return ResponseEntity.ok(response);
            } else {
                response.put("success", false);
                response.put("message", "Invalid or expired token");
                response.put("timestamp", System.currentTimeMillis());
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
            }
            
        } catch (Exception e) {
            response.put("success", false);
            response.put("message", "Token refresh failed: " + e.getMessage());
            response.put("timestamp", System.currentTimeMillis());
            return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
        }
    }
}
