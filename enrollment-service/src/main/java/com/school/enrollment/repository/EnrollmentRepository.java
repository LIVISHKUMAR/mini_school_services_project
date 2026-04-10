package com.school.enrollment.repository;

import com.school.enrollment.entity.Enrollment;
import com.school.enrollment.entity.EnrollmentStatus;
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
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    // Basic queries
    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);
    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    // Student enrollments
    List<Enrollment> findByStudentId(Long studentId);
    Page<Enrollment> findByStudentId(Long studentId, Pageable pageable);
    List<Enrollment> findByStudentIdAndStatus(Long studentId, EnrollmentStatus status);
    long countByStudentIdAndStatus(Long studentId, EnrollmentStatus status);

    // Course enrollments
    List<Enrollment> findByCourseId(Long courseId);
    Page<Enrollment> findByCourseId(Long courseId, Pageable pageable);
    List<Enrollment> findByCourseIdAndStatus(Long courseId, EnrollmentStatus status);
    long countByCourseIdAndStatus(Long courseId, EnrollmentStatus status);

    // Date-based queries
    List<Enrollment> findByEnrollmentDateBetween(LocalDate startDate, LocalDate endDate);
    List<Enrollment> findByEnrollmentDateBefore(LocalDate date);

    // Status queries
    List<Enrollment> findByStatus(EnrollmentStatus status);
    long countByStatus(EnrollmentStatus status);

    // Drop-related queries
    List<Enrollment> findByDropDateIsNotNull();
    List<Enrollment> findByDropDateBefore(LocalDate date);

    // Grade queries
    List<Enrollment> findByGradeIsNotNull();
    List<Enrollment> findByGradePointsGreaterThanEqual(Double minPoints);

    // Complex queries
    @Query("SELECT e FROM Enrollment e WHERE e.studentId = :studentId AND e.status = 'ACTIVE'")
    List<Enrollment> findActiveEnrollmentsByStudent(@Param("studentId") Long studentId);

    @Query("SELECT e.courseId FROM Enrollment e WHERE e.studentId = :studentId AND e.status = 'ACTIVE'")
    List<Long> findActiveCourseIdsByStudent(@Param("studentId") Long studentId);

    @Query("SELECT COUNT(e) FROM Enrollment e WHERE e.courseId = :courseId AND e.status = 'ACTIVE'")
    long countActiveEnrollmentsByCourse(@Param("courseId") Long courseId);

    // Bulk operations
    @Modifying
    @Transactional
    @Query("UPDATE Enrollment e SET e.status = :status WHERE e.id = :enrollmentId")
    int updateEnrollmentStatus(@Param("enrollmentId") Long enrollmentId,
                               @Param("status") EnrollmentStatus status);

    @Modifying
    @Transactional
    @Query("UPDATE Enrollment e SET e.status = 'DROPPED', e.dropDate = CURRENT_DATE WHERE e.id = :enrollmentId")
    int dropEnrollment(@Param("enrollmentId") Long enrollmentId);

    // Aggregate queries
    @Query("SELECT e.courseId, COUNT(e) FROM Enrollment e WHERE e.status = 'ACTIVE' GROUP BY e.courseId")
    List<Object[]> getEnrollmentCountByCourse();

    @Query("SELECT FUNCTION('DATE_TRUNC', 'month', e.enrollmentDate) as month, COUNT(e) " +
            "FROM Enrollment e WHERE e.enrollmentDate >= :startDate GROUP BY month ORDER BY month")
    List<Object[]> getEnrollmentTrends(@Param("startDate") LocalDate startDate);

    // Check for duplicates (for validation)
    @Query("SELECT CASE WHEN COUNT(e) > 0 THEN true ELSE false END FROM Enrollment e " +
            "WHERE e.studentId = :studentId AND e.courseId = :courseId AND e.status IN ('ACTIVE', 'COMPLETED')")
    boolean hasActiveOrCompletedEnrollment(@Param("studentId") Long studentId,
                                           @Param("courseId") Long courseId);

    // Get students enrolled in multiple courses
    @Query("SELECT e.studentId, COUNT(e) FROM Enrollment e WHERE e.status = 'ACTIVE' " +
            "GROUP BY e.studentId HAVING COUNT(e) >= :minCourses")
    List<Object[]> findStudentsWithManyEnrollments(@Param("minCourses") int minCourses);
}