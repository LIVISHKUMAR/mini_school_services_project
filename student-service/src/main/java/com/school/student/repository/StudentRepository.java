package com.school.student.repository;

import com.school.student.entity.Student;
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
public interface StudentRepository extends JpaRepository<Student, Long> {

    // Find by email (unique)
    Optional<Student> findByEmail(String email);

    // Check if email exists
    boolean existsByEmail(String email);

    // Find by student code
    Optional<Student> findByStudentCode(String studentCode);

    // Search by last name (ignores case)
    List<Student> findByLastNameContainingIgnoreCase(String lastName);

    // Find active students
    List<Student> findByIsActiveTrue();

    // Find students born after specific date
    List<Student> findByDateOfBirthAfter(LocalDate date);

    // Pagination and sorting
    Page<Student> findAll(Pageable pageable);

    // Custom JPQL query
    @Query("SELECT s FROM Student s WHERE s.email LIKE %:domain%")
    List<Student> findByEmailDomain(@Param("domain") String domain);

    // JPQL query
    @Query("SELECT s FROM Student s WHERE YEAR(s.dateOfBirth) = :year")
    List<Student> findStudentsBornInYear(@Param("year") int year);

    // Update query (modifying)
    @Modifying
    @Transactional
    @Query("UPDATE Student s SET s.isActive = false WHERE s.id = :id")
    int deactivateStudent(@Param("id") Long id);

    // Count active students
    @Query("SELECT COUNT(s) FROM Student s WHERE s.isActive = true")
    long countActiveStudents();

    // Find students by name pattern (both first and last)
    @Query("SELECT s FROM Student s WHERE " +
            "LOWER(s.firstName) LIKE LOWER(CONCAT('%', :name, '%')) OR " +
            "LOWER(s.lastName) LIKE LOWER(CONCAT('%', :name, '%'))")
    List<Student> searchByName(@Param("name") String name);
}