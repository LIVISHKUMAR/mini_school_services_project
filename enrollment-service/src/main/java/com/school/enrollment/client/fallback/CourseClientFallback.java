package com.school.enrollment.client.fallback;

import com.school.enrollment.client.CourseClient;
import com.school.enrollment.client.dto.CourseDto;
import com.school.enrollment.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class CourseClientFallback implements CourseClient {

    @Override
    public CourseDto getCourseById(Long id) {
        log.error("Course Service is unavailable! Cannot fetch course with id: {}", id);
        throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
    }

    @Override
    public CourseDto getCourseByCode(String courseCode) {
        log.error("Course Service is unavailable! Cannot fetch course with code: {}", courseCode);
        throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
    }

    @Override
    public boolean hasAvailableSeats(Long id) {
        log.error("Course Service is unavailable! Cannot check available seats for course: {}", id);
        throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
    }

    @Override
    public Long getAllCoursesCount() {
        log.error("Course Service is unavailable! Cannot get courses count");
        throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
    }

    @Override
    public boolean incrementEnrollment(Long id) {
        log.error("Course Service is unavailable! Cannot increment enrollment for course: {}", id);
        throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
    }

    @Override
    public boolean decrementEnrollment(Long id) {
        log.error("Course Service is unavailable! Cannot decrement enrollment for course: {}", id);
        throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
    }

    @Override
    public boolean isCourseActive(Long id) {
        log.error("Course Service is unavailable! Cannot check if course is active: {}", id);
        throw new ServiceUnavailableException("Course Service is currently unavailable. Please try again later.");
    }
}