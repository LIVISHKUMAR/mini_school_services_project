package com.school.attendance.client.fallback;

import com.school.attendance.client.EnrollmentClient;
import com.school.attendance.client.dto.EnrollmentDto;
import com.school.attendance.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.util.Collections;
import java.util.List;

@Slf4j
@Component
public class EnrollmentClientFallback implements EnrollmentClient {

    @Override
    public boolean isStudentEnrolled(Long studentId, Long courseId) {
        log.error("Enrollment Service unavailable! Cannot check enrollment for student: {}, course: {}",
                studentId, courseId);
        throw new ServiceUnavailableException("Enrollment Service is currently unavailable");
    }

    @Override
    public List<EnrollmentDto> getEnrollmentsByStudent(Long studentId) {
        log.error("Enrollment Service unavailable! Cannot fetch enrollments for student: {}", studentId);
        return Collections.emptyList();
    }

    @Override
    public List<Long> getActiveStudentIdsForCourse(Long courseId) {
        log.error("Enrollment Service unavailable! Cannot fetch students for course: {}", courseId);
        return Collections.emptyList();
    }
}