package com.school.attendance.service;

import com.school.attendance.dto.AttendanceReportDto;
import com.school.attendance.dto.AttendanceRequestDto;
import com.school.attendance.dto.AttendanceResponseDto;
import com.school.attendance.entity.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface AttendanceService {

    // Mark attendance (STAFF only)
    AttendanceResponseDto markAttendance(AttendanceRequestDto requestDto, Long markedBy);

    // Get attendance by ID
    AttendanceResponseDto getAttendanceById(Long id);

    // Get attendance for a course on a specific date
    List<AttendanceResponseDto> getAttendanceByCourseAndDate(Long courseId, LocalDate date);
    Page<AttendanceResponseDto> getAttendanceByCourseAndDatePaginated(
            Long courseId, LocalDate date, Pageable pageable);

    // Get attendance for a student
    List<AttendanceResponseDto> getAttendanceByStudent(Long studentId);
    List<AttendanceResponseDto> getAttendanceByStudentAndCourse(Long studentId, Long courseId);
    List<AttendanceResponseDto> getAttendanceByStudentAndDateRange(
            Long studentId, LocalDate startDate, LocalDate endDate);

    // Reports and Analytics
    AttendanceReportDto getStudentAttendanceReport(Long studentId, Long courseId);
    List<AttendanceReportDto> getCourseAttendanceReport(Long courseId);
    Map<String, Object> getAttendanceStatistics(Long courseId, LocalDate startDate, LocalDate endDate);

    // Validation methods
    boolean hasAttendanceBeenMarked(Long studentId, Long courseId, LocalDate date);
    boolean isStudentEnrolledInCourse(Long studentId, Long courseId);
}