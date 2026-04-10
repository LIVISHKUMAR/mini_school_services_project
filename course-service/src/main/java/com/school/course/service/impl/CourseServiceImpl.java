package com.school.course.service.impl;

import com.school.common.exception.ResourceNotFoundException;
import com.school.common.exception.ValidationException;
import com.school.course.dto.CourseRequestDto;
import com.school.course.dto.CourseResponseDto;
import com.school.course.entity.Course;
import com.school.course.entity.CourseStatus;
import com.school.course.mapper.CourseMapper;
import com.school.course.repository.CourseRepository;
import com.school.course.service.CourseService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;
    private final CourseMapper courseMapper;

    @Override
    @Transactional
    @CacheEvict(value = {"courses", "course_by_code"}, allEntries = true)
    public CourseResponseDto createCourse(CourseRequestDto requestDto) {
        log.info("Creating new course with code: {}", requestDto.getCourseCode());

        // Validate unique course code
        if (courseRepository.existsByCourseCode(requestDto.getCourseCode())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("courseCode", "Course with this code already exists");
            throw new ValidationException("Duplicate course code", errors);
        }

        // Validate unique course name
        if (courseRepository.existsByCourseName(requestDto.getCourseName())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("courseName", "Course with this name already exists");
            throw new ValidationException("Duplicate course name", errors);
        }

        // Validate date range
        if (requestDto.getStartDate() != null && requestDto.getEndDate() != null &&
                requestDto.getStartDate().isAfter(requestDto.getEndDate())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("endDate", "End date must be after start date");
            throw new ValidationException("Invalid date range", errors);
        }

        // Convert DTO to Entity
        Course course = courseMapper.toEntity(requestDto);

        // Set default status
        course.setStatus(CourseStatus.DRAFT);

        // Save to database
        Course savedCourse = courseRepository.save(course);
        log.info("Course created successfully with id: {}", savedCourse.getId());

        return courseMapper.toResponseDto(savedCourse);
    }

    @Override
    @Cacheable(value = "courses", key = "#id")
    public CourseResponseDto getCourseById(Long id) {
        log.debug("Fetching course by id: {}", id);

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));

        return courseMapper.toResponseDto(course);
    }

    @Override
    @Cacheable(value = "course_by_code", key = "#courseCode")
    public CourseResponseDto getCourseByCode(String courseCode) {
        log.debug("Fetching course by code: {}", courseCode);

        Course course = courseRepository.findByCourseCode(courseCode)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "code", courseCode));

        return courseMapper.toResponseDto(course);
    }

    @Override
    public CourseResponseDto getCourseByName(String courseName) {
        log.debug("Fetching course by name: {}", courseName);

        Course course = courseRepository.findByCourseName(courseName)
                .orElseThrow(() -> new ResourceNotFoundException("Course", "name", courseName));

        return courseMapper.toResponseDto(course);
    }

    @Override
    public List<CourseResponseDto> getAllCourses() {
        log.debug("Fetching all courses");

        List<Course> courses = courseRepository.findAll();
        return courseMapper.toResponseDtoList(courses);
    }

    @Override
    public Page<CourseResponseDto> getAllCoursesPaginated(Pageable pageable) {
        log.debug("Fetching courses with pagination: page={}, size={}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<Course> coursePage = courseRepository.findAll(pageable);
        return coursePage.map(courseMapper::toResponseDto);
    }

    @Override
    public List<CourseResponseDto> searchCourses(String keyword) {
        log.debug("Searching courses by keyword: {}", keyword);

        List<Course> courses = courseRepository.searchCourses(keyword);
        return courseMapper.toResponseDtoList(courses);
    }

    @Override
    public Page<CourseResponseDto> searchCoursesPaginated(String keyword, Pageable pageable) {
        log.debug("Searching courses paginated: keyword={}, page={}", keyword, pageable.getPageNumber());

        Page<Course> coursePage = courseRepository.searchCoursesPaginated(keyword, pageable);
        return coursePage.map(courseMapper::toResponseDto);
    }

    @Override
    public List<CourseResponseDto> getCoursesByDepartment(String department) {
        log.debug("Fetching courses for department: {}", department);

        List<Course> courses = courseRepository.findByDepartment(department);
        return courseMapper.toResponseDtoList(courses);
    }

    @Override
    public List<CourseResponseDto> getCoursesByInstructor(String instructor) {
        log.debug("Fetching courses for instructor: {}", instructor);

        List<Course> courses = courseRepository.findByInstructor(instructor);
        return courseMapper.toResponseDtoList(courses);
    }

    @Override
    public List<CourseResponseDto> getActiveCourses() {
        log.debug("Fetching active courses");

        List<Course> courses = courseRepository.findByIsActiveTrue();
        return courseMapper.toResponseDtoList(courses);
    }

    @Override
    public List<CourseResponseDto> getCoursesWithAvailableSeats() {
        log.debug("Fetching courses with available seats");

        List<Course> courses = courseRepository.findCoursesWithAvailableSeats();
        return courseMapper.toResponseDtoList(courses);
    }

    @Override
    public List<CourseResponseDto> getCoursesByCreditsRange(Integer minCredits, Integer maxCredits) {
        log.debug("Fetching courses with credits between {} and {}", minCredits, maxCredits);

        List<Course> courses = courseRepository.findByCreditsBetween(minCredits, maxCredits);
        return courseMapper.toResponseDtoList(courses);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"courses", "course_by_code"}, key = "#id")
    public CourseResponseDto updateCourse(Long id, CourseRequestDto requestDto) {
        log.info("Updating course with id: {}", id);

        // Find existing course
        Course existingCourse = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));

        // Check if course code is being changed (not allowed)
        if (!existingCourse.getCourseCode().equals(requestDto.getCourseCode())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("courseCode", "Course code cannot be changed");
            throw new ValidationException("Invalid field modification", errors);
        }

        // Check if course name is being changed and if it's already taken
        if (!existingCourse.getCourseName().equals(requestDto.getCourseName()) &&
                courseRepository.existsByCourseName(requestDto.getCourseName())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("courseName", "Course name already taken");
            throw new ValidationException("Duplicate course name", errors);
        }

        // Validate date range
        if (requestDto.getStartDate() != null && requestDto.getEndDate() != null &&
                requestDto.getStartDate().isAfter(requestDto.getEndDate())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("endDate", "End date must be after start date");
            throw new ValidationException("Invalid date range", errors);
        }

        // Update entity
        courseMapper.updateEntity(existingCourse, requestDto);

        // Auto-update status based on dates if needed
        updateCourseStatusBasedOnDates(existingCourse);

        // Save updated entity
        Course updatedCourse = courseRepository.save(existingCourse);
        log.info("Course updated successfully with id: {}", id);

        return courseMapper.toResponseDto(updatedCourse);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"courses", "course_by_code"}, key = "#id")
    public CourseResponseDto updateCourseStatus(Long id, CourseStatus status) {
        log.info("Updating course status: id={}, status={}", id, status);

        int updatedCount = courseRepository.updateCourseStatus(id, status);
        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Course", id);
        }

        return getCourseById(id);
    }

    @Override
    @Transactional
    public boolean incrementEnrollment(Long courseId) {
        log.debug("Incrementing enrollment for course: {}", courseId);

        // Check if course exists and has available seats
        if (!hasAvailableSeats(courseId)) {
            log.warn("Course {} has no available seats", courseId);
            return false;
        }

        int updatedCount = courseRepository.incrementEnrollment(courseId);

        // If course becomes full, update status
        if (updatedCount > 0) {
            Course course = courseRepository.findById(courseId).orElse(null);
            if (course != null && course.isFull()) {
                courseRepository.updateCourseStatus(courseId, CourseStatus.FULL);
            }
        }

        return updatedCount > 0;
    }

    @Override
    @Transactional
    public boolean decrementEnrollment(Long courseId) {
        log.debug("Decrementing enrollment for course: {}", courseId);

        int updatedCount = courseRepository.decrementEnrollment(courseId);

        // If course was full and now has seats, update status
        if (updatedCount > 0) {
            Course course = courseRepository.findById(courseId).orElse(null);
            if (course != null && course.hasAvailableSeats() && course.getStatus() == CourseStatus.FULL) {
                courseRepository.updateCourseStatus(courseId, CourseStatus.ACTIVE);
            }
        }

        return updatedCount > 0;
    }

    @Override
    @Transactional
    @CacheEvict(value = {"courses", "course_by_code"}, key = "#id")
    public void deleteCourse(Long id) {
        log.info("Deleting course with id: {}", id);

        Course course = courseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Course", id));

        // Check if course has enrollments
        if (course.getCurrentEnrollment() > 0) {
            throw new ValidationException("Cannot delete course with active enrollments",
                    Map.of("courseId", "Course has " + course.getCurrentEnrollment() + " enrolled students"));
        }

        courseRepository.delete(course);
        log.info("Course deleted successfully with id: {}", id);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"courses", "course_by_code"}, key = "#id")
    public void deactivateCourse(Long id) {
        log.info("Deactivating course with id: {}", id);

        int updatedCount = courseRepository.deactivateCourse(id);
        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Course", id);
        }
        log.info("Course deactivated successfully with id: {}", id);
    }

    @Override
    @Transactional
    @CacheEvict(value = {"courses", "course_by_code"}, key = "#id")
    public void activateCourse(Long id) {
        log.info("Activating course with id: {}", id);

        int updatedCount = courseRepository.activateCourse(id);
        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Course", id);
        }
        log.info("Course activated successfully with id: {}", id);
    }

    @Override
    public boolean existsByCourseCode(String courseCode) {
        return courseRepository.existsByCourseCode(courseCode);
    }

    @Override
    public boolean existsByCourseName(String courseName) {
        return courseRepository.existsByCourseName(courseName);
    }

    @Override
    public boolean hasAvailableSeats(Long courseId) {
        return courseRepository.hasAvailableSeats(courseId);
    }

    @Override
    public boolean isCourseActive(Long courseId) {
        Course course = courseRepository.findById(courseId).orElse(null);
        return course != null && course.isActive();
    }

    @Override
    public long getTotalCoursesCount() {
        return courseRepository.count();
    }

    @Override
    public long getActiveCoursesCount() {
        return courseRepository.countByStatus(CourseStatus.ACTIVE);
    }

    @Override
    public long getCoursesByStatusCount(CourseStatus status) {
        return courseRepository.countByStatus(status);
    }

    @Override
    public List<Object[]> getCourseStatisticsByDepartment() {
        return courseRepository.countCoursesByDepartment();
    }

    // Helper method to auto-update status based on dates
    private void updateCourseStatusBasedOnDates(Course course) {
        LocalDate today = LocalDate.now();

        if (course.getStartDate() != null && course.getEndDate() != null) {
            if (today.isBefore(course.getStartDate())) {
                course.setStatus(CourseStatus.DRAFT);
            } else if (today.isAfter(course.getEndDate())) {
                course.setStatus(CourseStatus.COMPLETED);
            } else if (course.getStatus() != CourseStatus.FULL) {
                course.setStatus(CourseStatus.ACTIVE);
            }
        }
    }
}