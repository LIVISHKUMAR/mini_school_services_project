package com.school.attendance.repository;

import com.school.attendance.entity.Attendance;
import com.school.attendance.entity.AttendanceStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    // Find by composite key
    Optional<Attendance> findByStudentIdAndCourseIdAndAttendanceDate(
            Long studentId, Long courseId, LocalDate attendanceDate);

    boolean existsByStudentIdAndCourseIdAndAttendanceDate(
            Long studentId, Long courseId, LocalDate attendanceDate);

    // Student attendance queries
    List<Attendance> findByStudentId(Long studentId);
    List<Attendance> findByStudentIdAndCourseId(Long studentId, Long courseId);
    List<Attendance> findByStudentIdAndAttendanceDateBetween(
            Long studentId, LocalDate startDate, LocalDate endDate);

    // Course attendance queries
    List<Attendance> findByCourseId(Long courseId);
    List<Attendance> findByCourseIdAndAttendanceDate(Long courseId, LocalDate date);
    Page<Attendance> findByCourseIdAndAttendanceDate(Long courseId, LocalDate date, Pageable pageable);

    // Date-based queries
    List<Attendance> findByAttendanceDate(LocalDate date);
    List<Attendance> findByAttendanceDateBetween(LocalDate startDate, LocalDate endDate);

    // Status-based queries
    List<Attendance> findByStatus(AttendanceStatus status);
    long countByStatus(AttendanceStatus status);

    // Aggregation queries
    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.courseId = :courseId AND a.attendanceDate = :date AND a.status = 'PRESENT'")
    long countPresentOnDate(@Param("courseId") Long courseId, @Param("date") LocalDate date);

    @Query("SELECT COUNT(a) FROM Attendance a WHERE a.courseId = :courseId AND a.attendanceDate = :date")
    long countTotalOnDate(@Param("courseId") Long courseId, @Param("date") LocalDate date);

    // Attendance rate calculation
    @Query("SELECT a.studentId, COUNT(a) FROM Attendance a WHERE a.courseId = :courseId AND a.status = 'PRESENT' GROUP BY a.studentId")
    List<Object[]> getPresentCountByStudent(@Param("courseId") Long courseId);

    @Query("SELECT a.studentId, COUNT(a) FROM Attendance a WHERE a.courseId = :courseId GROUP BY a.studentId")
    List<Object[]> getTotalAttendanceByStudent(@Param("courseId") Long courseId);

    // Weekly/Monthly reports
    @Query("SELECT a.attendanceDate as week, " +
            "COUNT(CASE WHEN a.status = 'PRESENT' THEN 1 END) as present, " +
            "COUNT(CASE WHEN a.status = 'ABSENT' THEN 1 END) as absent, " +
            "COUNT(CASE WHEN a.status = 'LATE' THEN 1 END) as late " +
            "FROM Attendance a WHERE a.courseId = :courseId GROUP BY a.attendanceDate ORDER BY week")
    List<Object[]> getWeeklyAttendanceReport(@Param("courseId") Long courseId);

    // Bulk operations (for reporting, not modification)
    @Query("SELECT a.studentId, COUNT(a) as total, " +
            "SUM(CASE WHEN a.status = 'PRESENT' THEN 1 ELSE 0 END) as present " +
            "FROM Attendance a WHERE a.courseId = :courseId GROUP BY a.studentId")
    List<Object[]> getAttendanceSummaryByCourse(@Param("courseId") Long courseId);
}