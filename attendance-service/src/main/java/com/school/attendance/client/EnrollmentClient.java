package com.school.attendance.client;

import com.school.attendance.client.dto.EnrollmentDto;
import com.school.attendance.client.fallback.EnrollmentClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestParam;

import java.util.List;

@FeignClient(name = "enrollment-service",
        url = "${enrollment.service.url:http://localhost:8083}",
        fallback = EnrollmentClientFallback.class)
public interface EnrollmentClient {

    @GetMapping("/api/enrollments/check")
    boolean isStudentEnrolled(
            @RequestParam("studentId") Long studentId,
            @RequestParam("courseId") Long courseId
    );

    @GetMapping("/api/enrollments/student/{studentId}")
    List<EnrollmentDto> getEnrollmentsByStudent(@PathVariable("studentId") Long studentId);

    @GetMapping("/api/enrollments/course/{courseId}/active/students")
    List<Long> getActiveStudentIdsForCourse(@PathVariable("courseId") Long courseId);
}