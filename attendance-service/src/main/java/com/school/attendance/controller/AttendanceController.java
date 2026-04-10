package com.school.attendance.controller;

import com.school.common.dto.response.ApiResponse;
import com.school.common.exception.UnauthorizedException;
import com.school.attendance.dto.AttendanceReportDto;
import com.school.attendance.dto.AttendanceRequestDto;
import com.school.attendance.dto.AttendanceResponseDto;
import com.school.attendance.service.AttendanceService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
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
@RequestMapping("/api/attendances")
@RequiredArgsConstructor
@Tag(name = "Attendance Management", description = "APIs for managing student attendance")
public class AttendanceController {

    private final AttendanceService attendanceService;

    /**
     * Mark Attendance - STAFF only
     */
    @PostMapping
    @Operation(summary = "Mark attendance", description = "Marks attendance for a student in a course. STAFF only.")
    public ResponseEntity<ApiResponse<AttendanceResponseDto>> markAttendance(
            @Valid @RequestBody AttendanceRequestDto requestDto,
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestHeader(value = "X-User-Id", required = false) Long userId) {

        validateStaffAccess(userRole);

        log.info("Request to mark attendance: studentId={}, courseId={}, date={}",
                requestDto.getStudentId(), requestDto.getCourseId(), requestDto.getAttendanceDate());

        AttendanceResponseDto response = attendanceService.markAttendance(requestDto, userId);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Attendance marked successfully", response));
    }

    /**
     * Get Attendance by ID - ADMIN and STAFF
     */
    @GetMapping("/{id}")
    @Operation(summary = "Get attendance by ID", description = "Retrieves a specific attendance record by its ID")
    public ResponseEntity<ApiResponse<AttendanceResponseDto>> getAttendanceById(
            @PathVariable @Min(1) Long id,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance by id: {}", id);

        AttendanceResponseDto response = attendanceService.getAttendanceById(id);

        return ResponseEntity.ok(ApiResponse.success("Attendance retrieved successfully", response));
    }

    /**
     * Get Attendance by Student - ADMIN and STAFF
     */
    @GetMapping("/student/{studentId}")
    @Operation(summary = "Get student attendance", description = "Retrieves all attendance records for a specific student")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByStudent(
            @PathVariable @Min(1) Long studentId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance for student: {}", studentId);

        List<AttendanceResponseDto> response = attendanceService.getAttendanceByStudent(studentId);

        return ResponseEntity.ok(ApiResponse.success("Attendance records retrieved successfully", response));
    }

    /**
     * Get Attendance by Student and Course - ADMIN and STAFF
     */
    @GetMapping("/student/{studentId}/course/{courseId}")
    @Operation(summary = "Get student attendance for course", description = "Retrieves attendance records for a specific student in a course")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByStudentAndCourse(
            @PathVariable @Min(1) Long studentId,
            @PathVariable @Min(1) Long courseId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance for student {} in course {}", studentId, courseId);

        List<AttendanceResponseDto> response = attendanceService.getAttendanceByStudentAndCourse(studentId, courseId);

        return ResponseEntity.ok(ApiResponse.success("Attendance records retrieved successfully", response));
    }

    /**
     * Get Attendance by Student and Date Range - ADMIN and STAFF
     */
    @GetMapping("/student/{studentId}/range")
    @Operation(summary = "Get student attendance by date range", description = "Retrieves attendance records for a student within a date range")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByStudentAndDateRange(
            @PathVariable @Min(1) Long studentId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance for student {} from {} to {}", studentId, startDate, endDate);

        List<AttendanceResponseDto> response = attendanceService.getAttendanceByStudentAndDateRange(studentId, startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success("Attendance records retrieved successfully", response));
    }

    /**
     * Get Attendance by Course and Date - ADMIN and STAFF
     */
    @GetMapping("/course/{courseId}/date/{date}")
    @Operation(summary = "Get course attendance by date", description = "Retrieves attendance records for a course on a specific date")
    public ResponseEntity<ApiResponse<List<AttendanceResponseDto>>> getAttendanceByCourseAndDate(
            @PathVariable @Min(1) Long courseId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance for course {} on date {}", courseId, date);

        if (page >= 0 && size > 0) {
            Pageable pageable = PageRequest.of(page, size);
            Page<AttendanceResponseDto> response = attendanceService.getAttendanceByCourseAndDatePaginated(courseId, date, pageable);
            return ResponseEntity.ok(ApiResponse.success("Attendance records retrieved successfully", response.getContent()));
        } else {
            List<AttendanceResponseDto> response = attendanceService.getAttendanceByCourseAndDate(courseId, date);
            return ResponseEntity.ok(ApiResponse.success("Attendance records retrieved successfully", response));
        }
    }

    /**
     * Get Student Attendance Report - ADMIN and STAFF
     */
    @GetMapping("/report/student/{studentId}/course/{courseId}")
    @Operation(summary = "Get student attendance report", description = "Generates attendance report for a student in a course")
    public ResponseEntity<ApiResponse<AttendanceReportDto>> getStudentAttendanceReport(
            @PathVariable @Min(1) Long studentId,
            @PathVariable @Min(1) Long courseId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance report for student {} in course {}", studentId, courseId);

        AttendanceReportDto response = attendanceService.getStudentAttendanceReport(studentId, courseId);

        return ResponseEntity.ok(ApiResponse.success("Report generated successfully", response));
    }

    /**
     * Get Course Attendance Report - ADMIN and STAFF
     */
    @GetMapping("/report/course/{courseId}")
    @Operation(summary = "Get course attendance report", description = "Generates attendance report for a course")
    public ResponseEntity<ApiResponse<List<AttendanceReportDto>>> getCourseAttendanceReport(
            @PathVariable @Min(1) Long courseId,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance report for course {}", courseId);

        List<AttendanceReportDto> response = attendanceService.getCourseAttendanceReport(courseId);

        return ResponseEntity.ok(ApiResponse.success("Report generated successfully", response));
    }

    /**
     * Get Attendance Statistics - ADMIN and STAFF
     */
    @GetMapping("/statistics/course/{courseId}")
    @Operation(summary = "Get attendance statistics", description = "Returns attendance statistics for a course")
    public ResponseEntity<ApiResponse<Map<String, Object>>> getAttendanceStatistics(
            @PathVariable @Min(1) Long courseId,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateAccess(userRole);

        log.info("Request to get attendance statistics for course {} from {} to {}", courseId, startDate, endDate);

        Map<String, Object> statistics = attendanceService.getAttendanceStatistics(courseId, startDate, endDate);

        return ResponseEntity.ok(ApiResponse.success("Statistics retrieved successfully", statistics));
    }

    /**
     * Check if attendance already marked - STAFF only
     */
    @GetMapping("/check")
    @Operation(summary = "Check attendance", description = "Checks if attendance is already marked for a student on a specific date")
    public ResponseEntity<ApiResponse<Boolean>> checkAttendance(
            @RequestParam Long studentId,
            @RequestParam Long courseId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestHeader(value = "X-User-Role", required = false) String userRole) {

        validateStaffAccess(userRole);

        log.info("Request to check attendance: studentId={}, courseId={}, date={}", studentId, courseId, date);

        boolean isMarked = attendanceService.hasAttendanceBeenMarked(studentId, courseId, date);

        return ResponseEntity.ok(ApiResponse.success("Attendance check completed", isMarked));
    }

    private void validateAccess(String userRole) {
        if (userRole == null || (!"ADMIN".equals(userRole) && !"STAFF".equals(userRole))) {
            throw new UnauthorizedException("Only ADMIN and STAFF can access this resource");
        }
    }

    private void validateStaffAccess(String userRole) {
        if (!"STAFF".equals(userRole) && !"ADMIN".equals(userRole)) {
            throw new UnauthorizedException("Only STAFF and ADMIN can perform this action");
        }
    }
}
