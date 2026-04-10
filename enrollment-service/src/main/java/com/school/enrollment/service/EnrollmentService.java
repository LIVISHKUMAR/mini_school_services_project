package com.school.enrollment.service;

import com.school.enrollment.dto.EnrollmentRequestDto;
import com.school.enrollment.dto.EnrollmentResponseDto;
import com.school.enrollment.dto.EnrollmentSummaryDto;
import com.school.enrollment.entity.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface EnrollmentService {

    // Create enrollment
    EnrollmentResponseDto enrollStudent(EnrollmentRequestDto requestDto);

    // Read operations
    EnrollmentResponseDto getEnrollmentById(Long id);
    List<EnrollmentResponseDto> getEnrollmentsByStudent(Long studentId);
    Page<EnrollmentResponseDto> getEnrollmentsByStudentPaginated(Long studentId, Pageable pageable);
    List<EnrollmentResponseDto> getEnrollmentsByCourse(Long courseId);
    Page<EnrollmentResponseDto> getEnrollmentsByCoursePaginated(Long courseId, Pageable pageable);
    List<EnrollmentResponseDto> getActiveEnrollmentsByStudent(Long studentId);

    // Update operations
    EnrollmentResponseDto updateEnrollmentStatus(Long enrollmentId, EnrollmentStatus status);
    EnrollmentResponseDto dropEnrollment(Long enrollmentId);
    EnrollmentResponseDto completeEnrollment(Long enrollmentId, String grade, Double gradePoints);

    // Delete operations (revert enrollment)
    void revertEnrollment(Long enrollmentId);

    // Validation
    boolean isStudentEnrolledInCourse(Long studentId, Long courseId);
    long getActiveEnrollmentCountForStudent(Long studentId);
    long getActiveEnrollmentCountForCourse(Long courseId);

    // Statistics and Reports
    Map<String, Object> getEnrollmentStatistics();
    List<Object[]> getEnrollmentTrends(LocalDate startDate);
    Map<Long, Long> getEnrollmentCountByCourse();
}