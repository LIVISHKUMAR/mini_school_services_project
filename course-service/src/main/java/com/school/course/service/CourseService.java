package com.school.course.service;

import com.school.course.dto.CourseRequestDto;
import com.school.course.dto.CourseResponseDto;
import com.school.course.dto.CourseSummaryDto;
import com.school.course.entity.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDate;
import java.util.List;

public interface CourseService {

    // Create operations
    CourseResponseDto createCourse(CourseRequestDto requestDto);

    // Read operations
    CourseResponseDto getCourseById(Long id);
    CourseResponseDto getCourseByCode(String courseCode);
    CourseResponseDto getCourseByName(String courseName);
    List<CourseResponseDto> getAllCourses();
    Page<CourseResponseDto> getAllCoursesPaginated(Pageable pageable);

    // Search and filter
    List<CourseResponseDto> searchCourses(String keyword);
    Page<CourseResponseDto> searchCoursesPaginated(String keyword, Pageable pageable);
    List<CourseResponseDto> getCoursesByDepartment(String department);
    List<CourseResponseDto> getCoursesByInstructor(String instructor);
    List<CourseResponseDto> getActiveCourses();
    List<CourseResponseDto> getCoursesWithAvailableSeats();
    List<CourseResponseDto> getCoursesByCreditsRange(Integer minCredits, Integer maxCredits);

    // Update operations
    CourseResponseDto updateCourse(Long id, CourseRequestDto requestDto);
    CourseResponseDto updateCourseStatus(Long id, CourseStatus status);

    // Enrollment management (called by Enrollment Service)
    boolean incrementEnrollment(Long courseId);
    boolean decrementEnrollment(Long courseId);

    // Delete operations
    void deleteCourse(Long id);
    void deactivateCourse(Long id);
    void activateCourse(Long id);

    // Business validations
    boolean existsByCourseCode(String courseCode);
    boolean existsByCourseName(String courseName);
    boolean hasAvailableSeats(Long courseId);
    boolean isCourseActive(Long courseId);

    // Statistics
    long getTotalCoursesCount();
    long getActiveCoursesCount();
    long getCoursesByStatusCount(CourseStatus status);
    List<Object[]> getCourseStatisticsByDepartment();
}