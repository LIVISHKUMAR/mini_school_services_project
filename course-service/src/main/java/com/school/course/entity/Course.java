package com.school.course.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import javax.persistence.*;
import javax.validation.constraints.*;
import java.time.LocalDate;
import java.time.LocalDateTime;

@Entity
@Table(name = "courses",
        uniqueConstraints = {
                @UniqueConstraint(name = "uk_course_code", columnNames = "course_code"),
                @UniqueConstraint(name = "uk_course_name", columnNames = "course_name")
        },
        indexes = {
                @Index(name = "idx_course_code", columnList = "course_code"),
                @Index(name = "idx_course_name", columnList = "course_name"),
                @Index(name = "idx_course_status", columnList = "status"),
                @Index(name = "idx_course_department", columnList = "department")
        })
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Course {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "course_code", nullable = false, unique = true, length = 20)
    @NotBlank(message = "Course code is required")
    @Pattern(regexp = "^[A-Z]{2,4}[0-9]{3,4}$",
            message = "Course code must be format: DeptCode+Number (e.g., CS101, MATH201)")
    private String courseCode;

    @Column(name = "course_name", nullable = false, unique = true, length = 100)
    @NotBlank(message = "Course name is required")
    @Size(min = 3, max = 100, message = "Course name must be between 3 and 100 characters")
    private String courseName;

    @Column(columnDefinition = "TEXT")
    @Size(max = 2000, message = "Description cannot exceed 2000 characters")
    private String description;

    @Column(nullable = false)
    @NotNull(message = "Credits are required")
    @Min(value = 1, message = "Credits must be at least 1")
    @Max(value = 6, message = "Credits cannot exceed 6")
    private Integer credits;

    @Column(name = "department", length = 50)
    @NotBlank(message = "Department is required")
    private String department;

    @Column(name = "instructor", length = 100)
    private String instructor;

    @Column(name = "max_capacity")
    @Min(value = 1, message = "Maximum capacity must be at least 1")
    @Max(value = 200, message = "Maximum capacity cannot exceed 200")
    private Integer maxCapacity;

    @Column(name = "current_enrollment")
    private Integer currentEnrollment;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "end_date")
    private LocalDate endDate;

    @Column(name = "schedule", length = 200)
    private String schedule; // e.g., "Mon/Wed 10:00-11:30"

    @Column(name = "room", length = 50)
    private String room;

    @Column(name = "status")
    @Enumerated(EnumType.STRING)
    private CourseStatus status;

    @Column(name = "prerequisites", length = 500)
    private String prerequisites; // Comma-separated course codes

    @Column(name = "is_active")
    private Boolean isActive;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        if (isActive == null) {
            isActive = true;
        }
        if (status == null) {
            status = CourseStatus.DRAFT;
        }
        if (currentEnrollment == null) {
            currentEnrollment = 0;
        }
        if (maxCapacity == null) {
            maxCapacity = 50;
        }
    }

    @PreUpdate
    protected void onUpdate() {
        // Auto-update handled by @UpdateTimestamp
    }

    // Business methods
    public boolean isFull() {
        return currentEnrollment >= maxCapacity;
    }

    public boolean hasAvailableSeats() {
        return currentEnrollment < maxCapacity;
    }

    public int getAvailableSeats() {
        return maxCapacity - currentEnrollment;
    }

    public void incrementEnrollment() {
        if (!isFull()) {
            currentEnrollment++;
        }
    }

    public void decrementEnrollment() {
        if (currentEnrollment > 0) {
            currentEnrollment--;
        }
    }

    public boolean isActive() {
        return isActive && status == CourseStatus.ACTIVE;
    }
}