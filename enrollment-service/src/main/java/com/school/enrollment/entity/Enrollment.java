package com.school.enrollment.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_student_course", columnNames = {"student_id", "course_id"})
        },
        indexes = {
                @Index(name = "idx_enrollment_student", columnList = "student_id"),
                @Index(name = "idx_enrollment_course", columnList = "course_id"),
                @Index(name = "idx_enrollment_status", columnList = "status"),
                @Index(name = "idx_enrollment_date", columnList = "enrollment_date")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "student_id", nullable = false)
    @NotNull(message = "Student ID is required")
    private Long studentId;

    @Column(name = "course_id", nullable = false)
    @NotNull(message = "Course ID is required")
    private Long courseId;

    @Column(name = "enrollment_date", nullable = false)
    @NotNull(message = "Enrollment date is required")
    private LocalDate enrollmentDate;

    @Column(name = "status", nullable = false)
    @Enumerated(EnumType.STRING)
    private EnrollmentStatus status;

    @Column(name = "drop_date")
    private LocalDate dropDate;

    @Column(name = "grade")
    private String grade;

    @Column(name = "grade_points")
    private Double gradePoints;

    @Column(name = "completion_date")
    private LocalDate completionDate;

    @Column(name = "remarks", length = 500)
    private String remarks;

    @Column(name = "enrolled_by")
    private Long enrolledBy;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @Version
    @Column(name = "version")
    private Long version; // For optimistic locking

    @PrePersist
    protected void onCreate() {
        if (enrollmentDate == null) {
            enrollmentDate = LocalDate.now();
        }
        if (status == null) {
            status = EnrollmentStatus.ACTIVE;
        }
    }

    // Business methods
    public boolean isActive() {
        return status == EnrollmentStatus.ACTIVE;
    }

    public boolean isDropped() {
        return status == EnrollmentStatus.DROPPED;
    }

    public boolean isCompleted() {
        return status == EnrollmentStatus.COMPLETED;
    }

    public void drop() {
        this.status = EnrollmentStatus.DROPPED;
        this.dropDate = LocalDate.now();
    }

    public void complete(String grade, Double gradePoints) {
        this.status = EnrollmentStatus.COMPLETED;
        this.grade = grade;
        this.gradePoints = gradePoints;
        this.completionDate = LocalDate.now();
    }
}