package com.school.enrollment.controller;

import com.school.common.dto.response.ApiResponse;
import com.school.common.exception.UnauthorizedException;
import com.school.enrollment.dto.EnrollmentRequestDto;
import com.school.enrollment.dto.EnrollmentResponseDto;
import com.school.enrollment.dto.EnrollmentSummaryDto;
import com.school.enrollment.entity.EnrollmentStatus;
import com.school.enrollment.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/enrollments")
@RequiredArgsConstructor
@Tag(name = "Enrollment Management", description = "APIs for managing student course enrollments")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    /**
     * Enroll student in a course - ADMIN only
     */
    @PostMapping
    @Operation(summary = "Enroll student", description = "Enrolls a student in a course. Only ADMIN can perform this operation.")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> enrollStudent(
            @Valid @RequestBody EnrollmentRequestDto requestDto,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {

        validateAdminAccess(userRole);

        log.info("Request to enroll student: studentId={}, courseId={}",
                requestDto.getStudentId(), requestDto.getCourseId());

        requestDto.setEnrolledBy(userId);
        EnrollmentResponseDto response = enrollmentService.enrollStudent(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student enrolled successfully", response));
    }

    /**
     * Get enrollments by student - ADMIN and STAFF
     */
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get student enrollments", description = "Retrieves all enrollments for a specific student")
    public ResponseEntity<ApiResponse<List<EnrollmentResponseDto>>> getEnrollmentsByStudent(
            @PathVariable @Min(1) Long studentId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size,
            @RequestParam(required = false) EnrollmentStatus status,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get enrollments for student: {}", studentId);

        List<EnrollmentResponseDto> response;
        if (status != null && status == EnrollmentStatus.ACTIVE) {
            response = enrollmentService.getActiveEnrollmentsByStudent(studentId);
        } else {
            Pageable pageable = PageRequest.of(page, size, Sort.by("enrollmentDate").descending());
            Page<EnrollmentResponseDto> enrollmentPage =
                    enrollmentService.getEnrollmentsByStudentPaginated(studentId, pageable);
            response = enrollmentPage.getContent();
        }

        return ResponseEntity.ok(ApiResponse.success("Enrollments retrieved successfully", response));
    }

    /**
     * Get enrollments by course - ADMIN and STAFF
     */
    @GetMapping("/course/{courseId}")
    @Operation(summary = "Get course enrollments", description = "Retrieves all enrollments for a specific course")
    public ResponseEntity<ApiResponse<List<EnrollmentResponseDto>>> getEnrollmentsByCourse(
            @PathVariable @Min(1) Long courseId,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get enrollments for course: {}", courseId);

        Pageable pageable = PageRequest.of(page, size);
        Page<EnrollmentResponseDto> enrollmentPage =
                enrollmentService.getEnrollmentsByCoursePaginated(courseId, pageable);

        return ResponseEntity.ok(ApiResponse.success("Enrollments retrieved successfully",
                enrollmentPage.getContent()));
    }

    /**
     * Get enrollment by ID - ADMIN and STAFF
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get enrollment by ID", description = "Retrieves a specific enrollment by its ID")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> getEnrollmentById(
            @PathVariable @Min(1) Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get enrollment by id: {}", id);

        EnrollmentResponseDto response = enrollmentService.getEnrollmentById(id);

        return ResponseEntity.ok(ApiResponse.success("Enrollment retrieved successfully", response));
    }

    /**
     * Drop enrollment (revert) - ADMIN only
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Revert enrollment", description = "Permanently removes an enrollment. Only ADMIN can perform this operation.")
    public ResponseEntity<ApiResponse<Void>> revertEnrollment(
            @PathVariable @Min(1) Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAdminAccess(userRole);

        log.info("Request to revert enrollment: {}", id);

        enrollmentService.revertEnrollment(id);

        return ResponseEntity.ok(ApiResponse.success("Enrollment reverted successfully"));
    }

    /**
     * Drop enrollment (soft drop) - ADMIN only
     */
    @PatchMapping("/{id}/drop")
    @Operation(summary = "Drop enrollment", description = "Soft drops an enrollment (marks as dropped). Only ADMIN can perform this operation.")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> dropEnrollment(
            @PathVariable @Min(1) Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAdminAccess(userRole);

        log.info("Request to drop enrollment: {}", id);

        EnrollmentResponseDto response = enrollmentService.dropEnrollment(id);

        return ResponseEntity.ok(ApiResponse.success("Enrollment dropped successfully", response));
    }

    /**
     * Update enrollment status - ADMIN only
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update enrollment status", description = "Updates the status of an enrollment")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> updateEnrollmentStatus(
            @PathVariable @Min(1) Long id,
            @RequestParam EnrollmentStatus status,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAdminAccess(userRole);

        log.info("Request to update enrollment status: id={}, status={}", id, status);

        EnrollmentResponseDto response = enrollmentService.updateEnrollmentStatus(id, status);

        return ResponseEntity.ok(ApiResponse.success("Enrollment status updated successfully", response));
    }

    /**
     * Complete enrollment with grade - ADMIN only
     */
    @PatchMapping("/{id}/complete")
    @Operation(summary = "Complete enrollment", description = "Marks an enrollment as completed with a grade")
    public ResponseEntity<ApiResponse<EnrollmentResponseDto>> completeEnrollment(
            @PathVariable @Min(1) Long id,
            @RequestParam String grade,
            @RequestParam Double gradePoints,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAdminAccess(userRole);

        log.info("Request to complete enrollment: id={}, grade={}", id, grade);

        EnrollmentResponseDto response = enrollmentService.completeEnrollment(id, grade, gradePoints);

        return ResponseEntity.ok(ApiResponse.success("Enrollment completed successfully", response));
    }

    /**
     * Check if student is enrolled in course - ADMIN and STAFF
     */
    @GetMapping("/check")
    @Operation(summary = "Check enrollment", description = "Checks if a student is enrolled in a specific course")
    public ResponseEntity<ApiResponse<Boolean>> checkEnrollment(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to check enrollment: studentId={}, courseId={}", studentId, courseId);

        boolean isEnrolled = enrollmentService.isStudentEnrolledInCourse(studentId, courseId);

        return ResponseEntity.ok(ApiResponse.success("Enrollment check completed", isEnrolled));
    }

    /**
     * Get enrollment statistics - ADMIN and STAFF
     */
    @GetMapping("/statistics")
    @Operation(summary = "Get enrollment statistics", description = "Returns various statistics about enrollments")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getEnrollmentStatistics(
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get enrollment statistics");

        Map<String, Object> statistics = enrollmentService.getEnrollmentStatistics();

        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", statistics));
    }

    /**
     * Get enrollment trends - ADMIN and STAFF
     */
    @GetMapping("/trends")
    @Operation(summary = "Get enrollment trends", description = "Returns enrollment trends over time")
    public ResponseEntity<ApiResponse<List<Object[]>>> getEnrollmentTrends(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get enrollment trends from: {}", startDate);

        List<Object[]> trends = enrollmentService.getEnrollmentTrends(startDate);

        return ResponseEntity.ok(ApiResponse.success("Trends retrieved successfully", trends));
    }

    /**
     * Get enrollment count by course - ADMIN and STAFF
     */
    @GetMapping("/by-course")
    @Operation(summary = "Enrollment count by course", description = "Returns enrollment counts for each course")
    public ResponseEntity<ApiResponse<Map<Long, Long>>> getEnrollmentCountByCourse(
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get enrollment count by course");

        Map<Long, Long> counts = enrollmentService.getEnrollmentCountByCourse();

        return ResponseEntity.ok(ApiResponse.success("Counts retrieved successfully", counts));
    }

    private void validateAccess(String userRole) {
        if (userRole == null || (!"ADMIN".equals(userRole) && !"STAFF".equals(userRole))) {
            throw new UnauthorizedException("Only ADMIN and STAFF can access this resource");
        }
    }

    private void validateAdminAccess(String userRole) {
        if (!"ADMIN".equals(userRole)) {
            throw new UnauthorizedException("Only ADMIN can access this resource");
        }
    }
}
