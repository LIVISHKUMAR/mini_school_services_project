package com.school.enrollment.client;

import com.school.enrollment.client.dto.CourseDto;
import com.school.enrollment.client.fallback.CourseClientFallback;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;

@FeignClient(name = "course-service",
        url = "${course.service.url:http://localhost:8082}",
        fallback = CourseClientFallback.class)
public interface CourseClient {

    @GetMapping("/api/courses/{id}")
    CourseDto getCourseById(@PathVariable("id") Long id);

    @GetMapping("/api/courses/code/{courseCode}")
    CourseDto getCourseByCode(@PathVariable("courseCode") String courseCode);

    @GetMapping("/api/courses/{id}/available-seats")
    boolean hasAvailableSeats(@PathVariable("id") Long id);

    @PostMapping("/api/courses/{id}/increment-enrollment")
    boolean incrementEnrollment(@PathVariable("id") Long id);

    @PostMapping("/api/courses/{id}/decrement-enrollment")
    boolean decrementEnrollment(@PathVariable("id") Long id);

    @GetMapping("/api/courses/{id}/active")
    boolean isCourseActive(@PathVariable("id") Long id);

    @GetMapping("/api/courses/count")
    Long getAllCoursesCount();
}