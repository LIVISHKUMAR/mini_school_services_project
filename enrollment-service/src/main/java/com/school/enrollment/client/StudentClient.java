package com.school.enrollment.client;

import com.school.enrollment.client.dto.StudentDto;
import com.school.enrollment.client.fallback.StudentClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "student-service",
        url = "${student.service.url:http://localhost:8081}",
        fallback = StudentClientFallback.class)
public interface StudentClient {

    @GetMapping("/api/students/{id}")
    StudentDto getStudentById(@PathVariable("id") Long id);

    @GetMapping("/api/students/email/{email}")
    StudentDto getStudentByEmail(@PathVariable("email") String email);

    @GetMapping("/api/students/{id}/exists")
    boolean checkStudentExists(@PathVariable("id") Long id);

    @GetMapping("/api/students/count")
    Long getAllStudentsCount();
}