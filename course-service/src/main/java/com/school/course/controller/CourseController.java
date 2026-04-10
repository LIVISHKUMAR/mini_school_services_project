package com.school.course.controller;

import com.school.common.dto.response.ApiResponse;
import com.school.common.exception.UnauthorizedException;
import com.school.course.dto.CourseRequestDto;
import com.school.course.dto.CourseResponseDto;
import com.school.course.dto.CourseSummaryDto;
import com.school.course.entity.CourseStatus;
import com.school.course.service.CourseService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
@Tag(name = "Course Management", description = "APIs for managing course catalog")
public class CourseController {

    private final CourseService courseService;

    /**
     * Create a new course - ADMIN only
     */
    @PostMapping
    @Operation(summary = "Create a new course", description = "Creates a new course in the catalog. Only ADMIN can perform this operation.")
    public ResponseEntity<ApiResponse<CourseResponseDto>> createCourse(
            @Valid @RequestBody CourseRequestDto requestDto,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        if (!"ADMIN".equals(userRole)) {
            throw new UnauthorizedException("Only ADMIN can create courses");
        }

        log.info("Request to create course with code: {}", requestDto.getCourseCode());

        CourseResponseDto response = courseService.createCourse(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Course created successfully", response));
    }

    /**
     * Get all courses - ADMIN and STAFF
     */
    @GetMapping
    @Operation(summary = "Get all courses", description = "Retrieves all courses with optional pagination and filtering")
    public ResponseEntity<ApiResponse<List<CourseResponseDto>>> getAllCourses(
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir,
            @RequestParam(required = false) String department,
            @RequestParam(required = false) String instructor,
            @RequestParam(required = false) Boolean activeOnly,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get courses - Page: {}, Size: {}, Department: {}", page, size, department);

        // Apply filters if provided
        List<CourseResponseDto> response;
        if (department != null) {
            response = courseService.getCoursesByDepartment(department);
        } else if (instructor != null) {
            response = courseService.getCoursesByInstructor(instructor);
        } else if (activeOnly != null && activeOnly) {
            response = courseService.getActiveCourses();
        } else {
            Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ?
                    Sort.Direction.DESC : Sort.Direction.ASC;
            Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));
            Page<CourseResponseDto> coursePage = courseService.getAllCoursesPaginated(pageable);
            response = coursePage.getContent();
        }

        return ResponseEntity.ok(ApiResponse.success("Courses retrieved successfully", response));
    }

    /**
     * Get course by ID - ADMIN and STAFF
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID", description = "Retrieves a specific course by its ID")
    public ResponseEntity<ApiResponse<CourseResponseDto>> getCourseById(
            @PathVariable @Min(1) Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get course by id: {}", id);

        CourseResponseDto response = courseService.getCourseById(id);

        return ResponseEntity.ok(ApiResponse.success("Course retrieved successfully", response));
    }

    /**
     * Get course by code - ADMIN and STAFF
     */
    @GetMapping("/code/{courseCode}")
    @Operation(summary = "Get course by code", description = "Retrieves a specific course by its unique code")
    public ResponseEntity<ApiResponse<CourseResponseDto>> getCourseByCode(
            @PathVariable String courseCode,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get course by code: {}", courseCode);

        CourseResponseDto response = courseService.getCourseByCode(courseCode);

        return ResponseEntity.ok(ApiResponse.success("Course retrieved successfully", response));
    }

    /**
     * Update course - ADMIN only
     */
    @PutMapping("/{id}")
    @Operation(summary = "Update course", description = "Updates an existing course. Only ADMIN can perform this operation.")
    public ResponseEntity<ApiResponse<CourseResponseDto>> updateCourse(
            @PathVariable @Min(1) Long id,
            @Valid @RequestBody CourseRequestDto requestDto,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAdminAccess(userRole);

        log.info("Request to update course with id: {}", id);

        CourseResponseDto response = courseService.updateCourse(id, requestDto);

        return ResponseEntity.ok(ApiResponse.success("Course updated successfully", response));
    }

    /**
     * Update course status - ADMIN only
     */
    @PatchMapping("/{id}/status")
    @Operation(summary = "Update course status", description = "Updates the status of a course (ACTIVE, CLOSED, etc.)")
    public ResponseEntity<ApiResponse<CourseResponseDto>> updateCourseStatus(
            @PathVariable @Min(1) Long id,
            @RequestParam CourseStatus status,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAdminAccess(userRole);

        log.info("Request to update course status: id={}, status={}", id, status);

        CourseResponseDto response = courseService.updateCourseStatus(id, status);

        return ResponseEntity.ok(ApiResponse.success("Course status updated successfully", response));
    }

    /**
     * Delete course - ADMIN only
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "Delete course", description = "Permanently deletes a course. Only ADMIN can perform this operation.")
    public ResponseEntity<ApiResponse<Void>> deleteCourse(
            @PathVariable @Min(1) Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAdminAccess(userRole);

        log.info("Request to delete course with id: {}", id);

        courseService.deleteCourse(id);

        return ResponseEntity.ok(ApiResponse.success("Course deleted successfully"));
    }

    /**
     * Get course statistics - ADMIN and STAFF
     */
    @GetMapping("/statistics")
    @Operation(summary = "Get course statistics", description = "Returns various statistics about courses")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getCourseStatistics(
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get course statistics");

        Map<String, Object> statistics = new HashMap<>();
        statistics.put("totalCourses", courseService.getTotalCoursesCount());
        statistics.put("activeCourses", courseService.getActiveCoursesCount());

        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", statistics));
    }

    /**
     * Validate access for ADMIN and STAFF roles
     */
    private void validateAccess(String userRole) {
        if (userRole == null || (!"ADMIN".equals(userRole) && !"STAFF".equals(userRole))) {
            throw new UnauthorizedException("Only ADMIN and STAFF can access this resource");
        }
    }

    /**
     * Validate admin access
     */
    private void validateAdminAccess(String userRole) {
        if (!"ADMIN".equals(userRole)) {
            throw new UnauthorizedException("Only ADMIN can access this resource");
        }
    }
}
