package com.school.course.repository;

import com.school.course.entity.Course;
import com.school.course.entity.CourseStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface CourseRepository extends JpaRepository<Course, Long> {

    // Basic queries
    Optional<Course> findByCourseCode(String courseCode);
    Optional<Course> findByCourseName(String courseName);
    boolean existsByCourseCode(String courseCode);
    boolean existsByCourseName(String courseName);

    // Status-based queries
    List<Course> findByStatus(CourseStatus status);
    List<Course> findByIsActiveTrue();

    // Department queries
    List<Course> findByDepartment(String department);
    Page<Course> findByDepartment(String department, Pageable pageable);

    // Capacity queries
    List<Course> findByMaxCapacityGreaterThanEqual(Integer minCapacity);
    @Query("SELECT c FROM Course c WHERE c.currentEnrollment < c.maxCapacity")
    List<Course> findCoursesWithAvailableSeats(); // Courses with available seats

    // Date range queries
    List<Course> findByStartDateBetween(LocalDate startDate, LocalDate endDate);
    List<Course> findByEndDateBefore(LocalDate date);

    // Instructor queries
    List<Course> findByInstructor(String instructor);

    // Credit-based queries
    List<Course> findByCredits(Integer credits);
    List<Course> findByCreditsBetween(Integer minCredits, Integer maxCredits);

    // Search queries
    @Query("SELECT c FROM Course c WHERE " +
            "LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.courseName) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.description) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    List<Course> searchCourses(@Param("keyword") String keyword);

    // Paginated search
    @Query("SELECT c FROM Course c WHERE " +
            "LOWER(c.courseCode) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
            "LOWER(c.courseName) LIKE LOWER(CONCAT('%', :keyword, '%'))")
    Page<Course> searchCoursesPaginated(@Param("keyword") String keyword, Pageable pageable);

    // Update operations
    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.currentEnrollment = c.currentEnrollment + 1 WHERE c.id = :courseId AND c.currentEnrollment < c.maxCapacity")
    int incrementEnrollment(@Param("courseId") Long courseId);

    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.currentEnrollment = c.currentEnrollment - 1 WHERE c.id = :courseId AND c.currentEnrollment > 0")
    int decrementEnrollment(@Param("courseId") Long courseId);

    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.status = :status WHERE c.id = :courseId")
    int updateCourseStatus(@Param("courseId") Long courseId, @Param("status") CourseStatus status);

    // Aggregate queries
    @Query("SELECT COUNT(c) FROM Course c WHERE c.status = :status")
    long countByStatus(@Param("status") CourseStatus status);

    @Query("SELECT SUM(c.currentEnrollment) FROM Course c")
    Long getTotalEnrollments();

    @Query("SELECT AVG(c.currentEnrollment) FROM Course c")
    Double getAverageEnrollment();

    @Query("SELECT c.department, COUNT(c) FROM Course c GROUP BY c.department")
    List<Object[]> countCoursesByDepartment();

    // Bulk deactivation (soft delete)
    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.isActive = false WHERE c.id = :courseId")
    int deactivateCourse(@Param("courseId") Long courseId);

    @Modifying
    @Transactional
    @Query("UPDATE Course c SET c.isActive = true WHERE c.id = :courseId")
    int activateCourse(@Param("courseId") Long courseId);

    // Check capacity
    @Query("SELECT CASE WHEN (c.currentEnrollment < c.maxCapacity) THEN true ELSE false END FROM Course c WHERE c.id = :courseId")
    boolean hasAvailableSeats(@Param("courseId") Long courseId);

    // Get popular courses (most enrolled)
    @Query("SELECT c FROM Course c ORDER BY c.currentEnrollment DESC")
    Page<Course> findMostPopularCourses(Pageable pageable);

    // Custom native query for reporting
    @Query(value = "SELECT c.course_code, c.course_name, c.current_enrollment, c.max_capacity, " +
            "ROUND((CAST(c.current_enrollment AS FLOAT) / CAST(c.max_capacity AS FLOAT)) * 100, 2) as fill_rate " +
            "FROM courses c WHERE c.status = 'ACTIVE' ORDER BY fill_rate DESC", nativeQuery = true)
    List<Object[]> getCourseFillRates();
}