package com.school.student.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

@Configuration
@EnableWebSecurity
public class SecurityConfig {

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            // Disable CSRF since we're using stateless APIs
            .csrf().disable()
            
            // Authorize all requests - gateway handles authentication
            .authorizeHttpRequests(auth -> auth.anyRequest().permitAll())
            
            // Disable HTTP Basic and form login
            .httpBasic().disable()
            .formLogin().disable()
            
            // Disable session management for stateless APIs
            .sessionManagement().disable();

        return http.build();
    }
}
