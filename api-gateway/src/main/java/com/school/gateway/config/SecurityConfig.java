package com.school.gateway.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.reactive.EnableWebFluxSecurity;
import org.springframework.security.config.web.server.ServerHttpSecurity;
import org.springframework.security.web.server.SecurityWebFilterChain;

@Configuration
@EnableWebFluxSecurity
public class SecurityConfig {

    @Bean
    public SecurityWebFilterChain springSecurityFilterChain(ServerHttpSecurity http) {
        return http
                // Disable CSRF (not needed for stateless APIs)
                .csrf().disable()

                // Configure authorization rules
                .authorizeExchange()
                // Public endpoints
                .pathMatchers("/api/auth/**", "/actuator/**", "/swagger-ui/**", "/v3/api-docs/**").permitAll()
                // All other endpoints require authentication (handled by JwtAuthenticationFilter)
                .anyExchange().permitAll() // We'll let JwtAuthenticationFilter handle auth
                .and()

                // Use HTTP Basic (we're using JWT, so disable)
                .httpBasic().disable()

                // Disable form login
                .formLogin().disable()

                .build();
    }
}