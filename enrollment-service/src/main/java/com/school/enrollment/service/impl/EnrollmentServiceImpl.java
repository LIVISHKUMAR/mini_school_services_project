package com.school.enrollment.service.impl;

import com.school.common.exception.ResourceNotFoundException;
import com.school.common.exception.ValidationException;
import com.school.enrollment.client.CourseClient;
import com.school.enrollment.client.StudentClient;
import com.school.enrollment.client.dto.CourseDto;
import com.school.enrollment.client.dto.StudentDto;
import com.school.enrollment.dto.EnrollmentRequestDto;
import com.school.enrollment.dto.EnrollmentResponseDto;
import com.school.enrollment.entity.Enrollment;
import com.school.enrollment.entity.EnrollmentStatus;
import com.school.enrollment.exception.CourseFullException;
import com.school.enrollment.exception.DuplicateEnrollmentException;
import com.school.enrollment.mapper.EnrollmentMapper;
import com.school.enrollment.repository.EnrollmentRepository;
import com.school.enrollment.service.EnrollmentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.retry.annotation.Backoff;
import org.springframework.retry.annotation.Retryable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final EnrollmentMapper enrollmentMapper;
    private final StudentClient studentClient;
    private final CourseClient courseClient;

    @Value("${enrollment.max-per-student:8}")
    private int maxEnrollmentsPerStudent;

    @Override
    @Transactional
    @Retryable(value = OptimisticLockingFailureException.class,
            maxAttempts = 3,
            backoff = @Backoff(delay = 100, multiplier = 2))
    @CacheEvict(value = {"enrollments", "studentEnrollments", "courseEnrollments"}, allEntries = true)
    public EnrollmentResponseDto enrollStudent(EnrollmentRequestDto requestDto) {
        log.info("Processing enrollment request: studentId={}, courseId={}",
                requestDto.getStudentId(), requestDto.getCourseId());

        // Step 1: Validate student exists
        StudentDto student = validateAndGetStudent(requestDto.getStudentId());

        // Step 2: Validate course exists and is active
        CourseDto course = validateAndGetCourse(requestDto.getCourseId());

        // Step 3: Check if student is already enrolled
        if (enrollmentRepository.hasActiveOrCompletedEnrollment(
                requestDto.getStudentId(), requestDto.getCourseId())) {
            throw new DuplicateEnrollmentException(
                    requestDto.getStudentId(),
                    requestDto.getCourseId()
            );
        }

        // Step 4: Check if student has reached max enrollment limit
        long activeEnrollments = getActiveEnrollmentCountForStudent(requestDto.getStudentId());
        if (activeEnrollments >= maxEnrollmentsPerStudent) {
            Map<String, String> errors = new HashMap<>();
            errors.put("studentId", "Student already enrolled in " + activeEnrollments +
                    " courses. Maximum allowed is " + maxEnrollmentsPerStudent);
            throw new ValidationException("Maximum enrollment limit reached", errors);
        }

        // Step 5: Check if course has available seats
        if (!courseClient.hasAvailableSeats(requestDto.getCourseId())) {
            throw new CourseFullException("Course with ID " + requestDto.getCourseId() + " is full");
        }

        // Step 6: Create enrollment record
        Enrollment enrollment = enrollmentMapper.toEntity(requestDto);
        enrollment.setStatus(EnrollmentStatus.ACTIVE);

        Enrollment savedEnrollment = enrollmentRepository.save(enrollment);
        log.info("Enrollment record created with id: {}", savedEnrollment.getId());

        // Step 7: Increment course enrollment count
        boolean incremented = courseClient.incrementEnrollment(requestDto.getCourseId());
        if (!incremented) {
            // Rollback enrollment if course increment fails
            enrollmentRepository.delete(savedEnrollment);
            throw new CourseFullException("Course with ID " + requestDto.getCourseId() + " is full");
        }

        // Step 8: Build response with enriched data
        return buildEnrichedResponse(savedEnrollment, student, course);
    }

    @Override
    @Cacheable(value = "enrollments", key = "#id")
    public EnrollmentResponseDto getEnrollmentById(Long id) {
        log.debug("Fetching enrollment by id: {}", id);

        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", id));

        return buildEnrichedResponse(enrollment);
    }

    @Override
    @Cacheable(value = "studentEnrollments", key = "#studentId")
    public List<EnrollmentResponseDto> getEnrollmentsByStudent(Long studentId) {
        log.debug("Fetching all enrollments for student: {}", studentId);

        validateStudentExists(studentId);

        List<Enrollment> enrollments = enrollmentRepository.findByStudentId(studentId);
        return enrollments.stream()
                .map(this::buildEnrichedResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<EnrollmentResponseDto> getEnrollmentsByStudentPaginated(Long studentId, Pageable pageable) {
        log.debug("Fetching paginated enrollments for student: {}, page: {}",
                studentId, pageable.getPageNumber());

        validateStudentExists(studentId);

        Page<Enrollment> enrollmentPage = enrollmentRepository.findByStudentId(studentId, pageable);
        return enrollmentPage.map(this::buildEnrichedResponse);
    }

    @Override
    public List<EnrollmentResponseDto> getEnrollmentsByCourse(Long courseId) {
        log.debug("Fetching all enrollments for course: {}", courseId);

        validateCourseExists(courseId);

        List<Enrollment> enrollments = enrollmentRepository.findByCourseId(courseId);
        return enrollments.stream()
                .map(this::buildEnrichedResponse)
                .collect(Collectors.toList());
    }

    @Override
    public Page<EnrollmentResponseDto> getEnrollmentsByCoursePaginated(Long courseId, Pageable pageable) {
        log.debug("Fetching paginated enrollments for course: {}, page: {}",
                courseId, pageable.getPageNumber());

        validateCourseExists(courseId);

        Page<Enrollment> enrollmentPage = enrollmentRepository.findByCourseId(courseId, pageable);
        return enrollmentPage.map(this::buildEnrichedResponse);
    }

    @Override
    public List<EnrollmentResponseDto> getActiveEnrollmentsByStudent(Long studentId) {
        log.debug("Fetching active enrollments for student: {}", studentId);

        validateStudentExists(studentId);

        List<Enrollment> enrollments = enrollmentRepository.findActiveEnrollmentsByStudent(studentId);
        return enrollments.stream()
                .map(this::buildEnrichedResponse)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    @CacheEvict(value = {"enrollments", "studentEnrollments", "courseEnrollments"},
            key = "#enrollmentId")
    public EnrollmentResponseDto updateEnrollmentStatus(Long enrollmentId, EnrollmentStatus status) {
        log.info("Updating enrollment status: enrollmentId={}, status={}", enrollmentId, status);

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));

        EnrollmentStatus oldStatus = enrollment.getStatus();
        enrollment.setStatus(status);

        // Handle special cases
        if (status == EnrollmentStatus.DROPPED && oldStatus == EnrollmentStatus.ACTIVE) {
            enrollment.setDropDate(LocalDate.now());
            // Decrement course enrollment count
            courseClient.decrementEnrollment(enrollment.getCourseId());
        }

        if (status == EnrollmentStatus.COMPLETED) {
            enrollment.setCompletionDate(LocalDate.now());
        }

        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);
        log.info("Enrollment status updated successfully: {}", enrollmentId);

        return buildEnrichedResponse(updatedEnrollment);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"enrollments", "studentEnrollments", "courseEnrollments"},
            key = "#enrollmentId")
    public EnrollmentResponseDto dropEnrollment(Long enrollmentId) {
        log.info("Dropping enrollment: {}", enrollmentId);

        int updatedCount = enrollmentRepository.dropEnrollment(enrollmentId);
        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Enrollment", enrollmentId);
        }

        // Get the enrollment to decrement course count
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId).get();
        courseClient.decrementEnrollment(enrollment.getCourseId());

        return getEnrollmentById(enrollmentId);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"enrollments", "studentEnrollments", "courseEnrollments"},
            key = "#enrollmentId")
    public EnrollmentResponseDto completeEnrollment(Long enrollmentId, String grade, Double gradePoints) {
        log.info("Completing enrollment: {}, grade: {}", enrollmentId, grade);

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));

        enrollment.complete(grade, gradePoints);
        Enrollment updatedEnrollment = enrollmentRepository.save(enrollment);

        return buildEnrichedResponse(updatedEnrollment);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"enrollments", "studentEnrollments", "courseEnrollments"},
            key = "#enrollmentId")
    public void revertEnrollment(Long enrollmentId) {
        log.info("Reverting enrollment (deleting): {}", enrollmentId);

        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));

        // Only active enrollments can be reverted
        if (enrollment.isActive()) {
            // Decrement course enrollment count
            courseClient.decrementEnrollment(enrollment.getCourseId());
        }

        enrollmentRepository.delete(enrollment);
        log.info("Enrollment reverted successfully: {}", enrollmentId);
    }

    @Override
    public boolean isStudentEnrolledInCourse(Long studentId, Long courseId) {
        return enrollmentRepository.existsByStudentIdAndCourseId(studentId, courseId);
    }

    @Override
    public long getActiveEnrollmentCountForStudent(Long studentId) {
        return enrollmentRepository.countByStudentIdAndStatus(studentId, EnrollmentStatus.ACTIVE);
    }

    @Override
    public long getActiveEnrollmentCountForCourse(Long courseId) {
        return enrollmentRepository.countActiveEnrollmentsByCourse(courseId);
    }

    @Override
    public Map<String, Object> getEnrollmentStatistics() {
        log.debug("Fetching enrollment statistics");

        Map<String, Object> stats = new HashMap<>();
        stats.put("totalEnrollments", enrollmentRepository.count());
        stats.put("activeEnrollments", enrollmentRepository.countByStatus(EnrollmentStatus.ACTIVE));
        stats.put("completedEnrollments", enrollmentRepository.countByStatus(EnrollmentStatus.COMPLETED));
        stats.put("droppedEnrollments", enrollmentRepository.countByStatus(EnrollmentStatus.DROPPED));
        stats.put("averageEnrollmentsPerCourse", getAverageEnrollmentsPerCourse());
        stats.put("averageEnrollmentsPerStudent", getAverageEnrollmentsPerStudent());

        return stats;
    }

    @Override
    public List<Object[]> getEnrollmentTrends(LocalDate startDate) {
        log.debug("Fetching enrollment trends from: {}", startDate);
        return enrollmentRepository.getEnrollmentTrends(startDate);
    }

    @Override
    public Map<Long, Long> getEnrollmentCountByCourse() {
        List<Object[]> results = enrollmentRepository.getEnrollmentCountByCourse();
        return results.stream()
                .collect(Collectors.toMap(
                        row -> (Long) row[0],
                        row -> (Long) row[1]
                ));
    }

    // Helper methods
    private StudentDto validateAndGetStudent(Long studentId) {
        try {
            StudentDto student = studentClient.getStudentById(studentId);
            if (student == null || !student.getIsActive()) {
                throw new ResourceNotFoundException("Student", studentId);
            }
            return student;
        } catch (Exception e) {
            log.error("Failed to validate student: {}", studentId, e);
            throw new ResourceNotFoundException("Student", studentId);
        }
    }

    private CourseDto validateAndGetCourse(Long courseId) {
        try {
            CourseDto course = courseClient.getCourseById(courseId);
            if (course == null || !course.getIsAvailable()) {
                throw new ResourceNotFoundException("Active course", courseId);
            }
            return course;
        } catch (Exception e) {
            log.error("Failed to validate course: {}", courseId, e);
            throw new ResourceNotFoundException("Course", courseId);
        }
    }

    private void validateStudentExists(Long studentId) {
        boolean exists = studentClient.checkStudentExists(studentId);
        if (!exists) {
            throw new ResourceNotFoundException("Student", studentId);
        }
    }

    private void validateCourseExists(Long courseId) {
        try {
            courseClient.getCourseById(courseId);
        } catch (Exception e) {
            throw new ResourceNotFoundException("Course", courseId);
        }
    }

    private EnrollmentResponseDto buildEnrichedResponse(Enrollment enrollment) {
        try {
            StudentDto student = studentClient.getStudentById(enrollment.getStudentId());
            CourseDto course = courseClient.getCourseById(enrollment.getCourseId());
            return buildEnrichedResponse(enrollment, student, course);
        } catch (Exception e) {
            log.warn("Could not enrich enrollment response for id: {}", enrollment.getId());
            EnrollmentResponseDto response = enrollmentMapper.toResponseDto(enrollment);
            response.setStudentName("Unknown");
            response.setCourseName("Unknown");
            return response;
        }
    }

    private EnrollmentResponseDto buildEnrichedResponse(Enrollment enrollment,
                                                        StudentDto student,
                                                        CourseDto course) {
        EnrollmentResponseDto response = enrollmentMapper.toResponseDto(enrollment);
        response.setStudentName(student != null ? student.getFullName() : "Unknown");
        response.setStudentEmail(student != null ? student.getEmail() : "Unknown");
        response.setCourseCode(course != null ? course.getCourseCode() : "Unknown");
        response.setCourseName(course != null ? course.getCourseName() : "Unknown");
        response.setCredits(course != null ? course.getCredits() : null);
        return response;
    }

    private double getAverageEnrollmentsPerCourse() {
        long totalCourses = courseClient.getAllCoursesCount();
        if (totalCourses == 0) return 0;
        return (double) enrollmentRepository.count() / totalCourses;
    }

    private double getAverageEnrollmentsPerStudent() {
        long totalStudents = studentClient.getAllStudentsCount();
        if (totalStudents == 0) return 0;
        return (double) enrollmentRepository.count() / totalStudents;
    }
}