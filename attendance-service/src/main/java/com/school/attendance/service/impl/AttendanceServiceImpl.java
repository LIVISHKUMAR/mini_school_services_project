package com.school.attendance.service.impl;

import com.school.attendance.client.EnrollmentClient;
import com.school.attendance.client.StudentClient;
import com.school.attendance.client.dto.StudentDto;
import com.school.attendance.dto.AttendanceReportDto;
import com.school.attendance.dto.AttendanceRequestDto;
import com.school.attendance.dto.AttendanceResponseDto;
import com.school.attendance.entity.Attendance;
import com.school.attendance.entity.AttendanceStatus;
import com.school.attendance.mapper.AttendanceMapper;
import com.school.attendance.repository.AttendanceRepository;
import com.school.attendance.service.AttendanceService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Slf4j
@Service
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private final AttendanceRepository attendanceRepository;
    private final AttendanceMapper attendanceMapper;
    private final StudentClient studentClient;
    private final EnrollmentClient enrollmentClient;

    @Value("${attendance.allowed.future.days:7}")
    private int allowedFutureDays;

    @Value("${attendance.allowed.past.days:30}")
    private int allowedPastDays;

    public AttendanceServiceImpl(AttendanceRepository attendanceRepository,
                                AttendanceMapper attendanceMapper,
                                StudentClient studentClient,
                                EnrollmentClient enrollmentClient) {
        this.attendanceRepository = attendanceRepository;
        this.attendanceMapper = attendanceMapper;
        this.studentClient = studentClient;
        this.enrollmentClient = enrollmentClient;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"attendance", "courseAttendance", "studentAttendance"}, allEntries = true)
    public AttendanceResponseDto markAttendance(AttendanceRequestDto requestDto, Long markedBy) {
        log.info("Marking attendance: studentId={}, courseId={}, date={}, status={}",
                requestDto.getStudentId(), requestDto.getCourseId(),
                requestDto.getAttendanceDate(), requestDto.getStatus());

        // BUSINESS RULE 1: Check for duplicate attendance
        if (attendanceRepository.existsByStudentIdAndCourseIdAndAttendanceDate(
                requestDto.getStudentId(),
                requestDto.getCourseId(),
                requestDto.getAttendanceDate())) {

            log.warn("Duplicate attendance attempt: student={}, course={}, date={}",
                    requestDto.getStudentId(), requestDto.getCourseId(), requestDto.getAttendanceDate());

            throw new RuntimeException("Attendance already marked for this student on this date");
        }

        // BUSINESS RULE 2: Validate date
        LocalDate today = LocalDate.now();
        LocalDate maxFutureDate = today.plusDays(allowedFutureDays);
        LocalDate minPastDate = today.minusDays(allowedPastDays);

        if (requestDto.getAttendanceDate().isAfter(maxFutureDate)) {
            throw new RuntimeException("Cannot mark attendance for future dates beyond " + allowedFutureDays + " days");
        }

        if (requestDto.getAttendanceDate().isBefore(minPastDate)) {
            throw new RuntimeException("Cannot mark attendance for dates older than " + allowedPastDays + " days");
        }

        // BUSINESS RULE 3: Validate student exists
        StudentDto student = studentClient.getStudentById(requestDto.getStudentId());
        if (student == null) {
            throw new RuntimeException("Invalid student: " + requestDto.getStudentId());
        }

        // BUSINESS RULE 4: Validate student is enrolled in the course
        boolean isEnrolled = enrollmentClient.isStudentEnrolled(
                requestDto.getStudentId(),
                requestDto.getCourseId()
        );

        if (!isEnrolled) {
            log.warn("Attendance marking failed - Student {} not enrolled in course {}",
                    requestDto.getStudentId(), requestDto.getCourseId());
            throw new RuntimeException("Student not enrolled in course");
        }

        // Create attendance record
        Attendance attendance = attendanceMapper.toEntity(requestDto);
        attendance.setMarkedBy(markedBy);

        // Set check-in time if present
        if (attendance.getStatus() == AttendanceStatus.PRESENT && attendance.getCheckInTime() == null) {
            attendance.setCheckInTime(java.time.LocalDateTime.now());
        }

        Attendance savedAttendance = attendanceRepository.save(attendance);
        log.info("Attendance marked successfully with id: {}", savedAttendance.getId());

        // Build enriched response
        return buildEnrichedResponse(savedAttendance, student);
    }

    @Override
    @Cacheable(value = "attendance", key = "#id")
    public AttendanceResponseDto getAttendanceById(Long id) {
        log.debug("Fetching attendance by id: {}", id);

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Attendance not found with id: " + id));

        return buildEnrichedResponse(attendance);
    }

    @Override
    @Cacheable(value = "courseAttendance", key = "#courseId + '_' + #date")
    public List<AttendanceResponseDto> getAttendanceByCourseAndDate(Long courseId, LocalDate date) {
        log.info("Fetching attendance for course: {}, date: {}", courseId, date);

        List<Attendance> attendances = attendanceRepository.findByCourseIdAndAttendanceDate(courseId, date);

        // Sort by student name for consistent display
        List<AttendanceResponseDto> response = attendances.stream()
                .map(this::buildEnrichedResponse)
                .sorted(Comparator.comparing(AttendanceResponseDto::getStudentName))
                .collect(Collectors.toList());

        log.info("Found {} attendance records for course {} on date {}", response.size(), courseId, date);
        return response;
    }

    @Override
    public Page<AttendanceResponseDto> getAttendanceByCourseAndDatePaginated(
            Long courseId, LocalDate date, Pageable pageable) {
        log.debug("Fetching paginated attendance for course: {}, date: {}", courseId, date);

        Page<Attendance> attendancePage = attendanceRepository.findByCourseIdAndAttendanceDate(
                courseId, date, pageable);

        return attendancePage.map(this::buildEnrichedResponse);
    }

    @Override
    @Cacheable(value = "studentAttendance", key = "#studentId")
    public List<AttendanceResponseDto> getAttendanceByStudent(Long studentId) {
        log.debug("Fetching attendance for student: {}", studentId);

        List<Attendance> attendances = attendanceRepository.findByStudentId(studentId);
        return attendances.stream()
                .map(this::buildEnrichedResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceResponseDto> getAttendanceByStudentAndCourse(Long studentId, Long courseId) {
        log.debug("Fetching attendance for student: {}, course: {}", studentId, courseId);

        List<Attendance> attendances = attendanceRepository.findByStudentIdAndCourseId(studentId, courseId);
        return attendances.stream()
                .map(this::buildEnrichedResponse)
                .collect(Collectors.toList());
    }

    @Override
    public List<AttendanceResponseDto> getAttendanceByStudentAndDateRange(
            Long studentId, LocalDate startDate, LocalDate endDate) {
        log.debug("Fetching attendance for student: {} between {} and {}", studentId, startDate, endDate);

        List<Attendance> attendances = attendanceRepository.findByStudentIdAndAttendanceDateBetween(
                studentId, startDate, endDate);

        return attendances.stream()
                .map(this::buildEnrichedResponse)
                .collect(Collectors.toList());
    }

    @Override
    public AttendanceReportDto getStudentAttendanceReport(Long studentId, Long courseId) {
        log.info("Generating attendance report for student: {}, course: {}", studentId, courseId);

        // Get all attendance records for this student and course
        List<Attendance> attendances = attendanceRepository.findByStudentIdAndCourseId(studentId, courseId);

        int totalClasses = attendances.size();
        int presentCount = (int) attendances.stream().filter(Attendance::isPresent).count();
        int absentCount = (int) attendances.stream().filter(Attendance::isAbsent).count();
        int lateCount = (int) attendances.stream().filter(Attendance::isLate).count();

        // Get student info
        StudentDto student = studentClient.getStudentById(studentId);

        return AttendanceReportDto.builder()
                .studentId(studentId)
                .studentName(student != null ? student.getFullName() : "Unknown")
                .studentEmail(student != null ? student.getEmail() : "Unknown")
                .courseId(courseId)
                .courseName("Course " + courseId)
                .totalClasses(totalClasses)
                .presentCount(presentCount)
                .absentCount(absentCount)
                .lateCount(lateCount)
                .build();
    }

    @Override
    public List<AttendanceReportDto> getCourseAttendanceReport(Long courseId) {
        log.info("Generating attendance report for course: {}", courseId);

        // Get all students enrolled in this course
        List<Long> enrolledStudentIds = enrollmentClient.getActiveStudentIdsForCourse(courseId);

        // Generate report for each student
        List<AttendanceReportDto> reports = new ArrayList<>();
        for (Long studentId : enrolledStudentIds) {
            try {
                AttendanceReportDto report = getStudentAttendanceReport(studentId, courseId);
                reports.add(report);
            } catch (Exception e) {
                log.warn("Could not generate report for student {} in course {}: {}",
                        studentId, courseId, e.getMessage());
            }
        }

        // Sort by attendance percentage (descending)
        reports.sort((r1, r2) -> r2.getAttendancePercentage().compareTo(r1.getAttendancePercentage()));

        return reports;
    }

    @Override
    public Map<String, Object> getAttendanceStatistics(Long courseId, LocalDate startDate, LocalDate endDate) {
        log.info("Getting attendance statistics for course: {} between {} and {}", courseId, startDate, endDate);

        List<Attendance> attendances = attendanceRepository.findByAttendanceDateBetween(startDate, endDate);

        Map<String, Object> stats = new HashMap<>();

        // Overall statistics
        stats.put("totalAttendanceRecords", attendances.size());
        stats.put("presentCount", attendances.stream().filter(Attendance::isPresent).count());
        stats.put("absentCount", attendances.stream().filter(Attendance::isAbsent).count());
        stats.put("lateCount", attendances.stream().filter(Attendance::isLate).count());

        // Daily breakdown
        Map<LocalDate, Map<String, Long>> dailyStats = new TreeMap<>();
        for (Attendance attendance : attendances) {
            dailyStats.computeIfAbsent(attendance.getAttendanceDate(), k -> new HashMap<>());
            Map<String, Long> dayStats = dailyStats.get(attendance.getAttendanceDate());
            String status = attendance.getStatus().name();
            dayStats.put(status, dayStats.getOrDefault(status, 0L) + 1);
        }
        stats.put("dailyBreakdown", dailyStats);

        // Attendance rate percentage
        if (attendances.size() > 0) {
            double presentRate = (double) attendances.stream().filter(Attendance::isPresent).count() / attendances.size() * 100;
            stats.put("overallAttendanceRate", Math.round(presentRate * 100.0) / 100.0);
        }

        return stats;
    }

    @Override
    public boolean hasAttendanceBeenMarked(Long studentId, Long courseId, LocalDate date) {
        return attendanceRepository.existsByStudentIdAndCourseIdAndAttendanceDate(studentId, courseId, date);
    }

    @Override
    public boolean isStudentEnrolledInCourse(Long studentId, Long courseId) {
        return enrollmentClient.isStudentEnrolled(studentId, courseId);
    }

    // Helper method to enrich response with student details
    private AttendanceResponseDto buildEnrichedResponse(Attendance attendance) {
        AttendanceResponseDto response = attendanceMapper.toResponseDto(attendance);

        try {
            StudentDto student = studentClient.getStudentById(attendance.getStudentId());
            if (student != null) {
                response.setStudentName(student.getFullName());
                response.setStudentEmail(student.getEmail());
            }
        } catch (Exception e) {
            log.warn("Could not fetch student details for id: {}", attendance.getStudentId());
            response.setStudentName("Unknown");
        }

        return response;
    }

    private AttendanceResponseDto buildEnrichedResponse(Attendance attendance, StudentDto student) {
        AttendanceResponseDto response = attendanceMapper.toResponseDto(attendance);

        if (student != null) {
            response.setStudentName(student.getFullName());
            response.setStudentEmail(student.getEmail());
        }

        return response;
    }
}
