package com.school.gateway.config;

import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;

@Configuration
public class GatewayConfig {

    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()

                // Student Service Routes
                .route("student-service", r -> r
                        .path("/api/students/**")
                        .filters(f -> f
                                .addRequestHeader("X-Gateway", "API-Gateway"))
                        .uri("http://localhost:8081"))

                // Course Service Routes
                .route("course-service", r -> r
                        .path("/api/courses/**")
                        .filters(f -> f
                                .addRequestHeader("X-Gateway", "API-Gateway"))
                        .uri("http://localhost:8082"))

                // Enrollment Service Routes
                .route("enrollment-service", r -> r
                        .path("/api/enrollments/**")
                        .filters(f -> f
                                .addRequestHeader("X-Gateway", "API-Gateway"))
                        .uri("http://localhost:8083"))

                // Attendance Service Routes
                .route("attendance-service", r -> r
                        .path("/api/attendances/**")
                        .filters(f -> f
                                .addRequestHeader("X-Gateway", "API-Gateway"))
                        .uri("http://localhost:8084"))

                // Auth Service Routes (handled by AuthController in gateway)
                // No external routing needed for /api/auth/** endpoints

                .build();
    }
}