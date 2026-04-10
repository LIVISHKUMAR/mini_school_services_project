package com.school.attendance.client;

import com.school.attendance.client.dto.StudentDto;
import com.school.attendance.client.fallback.StudentClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

@FeignClient(name = "student-service",
        url = "${student.service.url:http://localhost:8081}",
        fallback = StudentClientFallback.class)
public interface StudentClient {

    @GetMapping("/api/students/{id}")
    StudentDto getStudentById(@PathVariable("id") Long id);

    @GetMapping("/api/students/{id}/exists")
    boolean checkStudentExists(@PathVariable("id") Long id);
}