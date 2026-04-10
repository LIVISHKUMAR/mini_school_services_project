package com.school.student.controller;

import com.school.common.dto.response.ApiResponse;
import com.school.common.exception.UnauthorizedException;
import com.school.student.dto.StudentRequestDto;
import com.school.student.dto.StudentResponseDto;
import com.school.student.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.*;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.Min;
import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/students")
@RequiredArgsConstructor
@Tag(name = "Student Management", description = "APIs for managing student information")
public class StudentController {

    private final StudentService studentService;

    /**
     * Create a new student - Accessible only to ADMIN
     */
    @PostMapping
    @Operation(summary = "Create a new student")
    public ResponseEntity<ApiResponse<StudentResponseDto>> createStudent(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @Valid @RequestBody StudentRequestDto requestDto) {

        if (!"ADMIN".equals(userRole)) {
            throw new UnauthorizedException("Only ADMIN can create students");
        }

        StudentResponseDto response = studentService.createStudent(requestDto);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ApiResponse.success("Student created successfully", response));
    }

    /**
     * Get all students
     */
    @GetMapping
    public ResponseEntity<ApiResponse<List<StudentResponseDto>>> getAllStudents(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @RequestParam(defaultValue = "0") @Min(0) int page,
            @RequestParam(defaultValue = "10") @Min(1) int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "asc") String sortDir) {

        if (!"ADMIN".equals(userRole) && !"STAFF".equals(userRole)) {
            throw new UnauthorizedException("Authentication required");
        }

        Sort.Direction direction = sortDir.equalsIgnoreCase("desc") ?
                Sort.Direction.DESC : Sort.Direction.ASC;

        Pageable pageable = PageRequest.of(page, size, Sort.by(direction, sortBy));

        Page<StudentResponseDto> studentPage = studentService.getAllStudentsPaginated(pageable);

        return ResponseEntity.ok(ApiResponse.success(
                "Students retrieved successfully",
                studentPage.getContent()
        ));
    }

    /**
     * Get student by ID
     */
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponseDto>> getStudentById(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @PathVariable @Min(1) Long id) {

        if (!"ADMIN".equals(userRole) && !"STAFF".equals(userRole)) {
            throw new UnauthorizedException("Authentication required");
        }

        StudentResponseDto response = studentService.getStudentById(id);

        return ResponseEntity.ok(ApiResponse.success("Student retrieved successfully", response));
    }

    /**
     * Delete student
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(
            @RequestHeader(value = "X-User-Role", required = false) String userRole,
            @PathVariable @Min(1) Long id) {

        if (!"ADMIN".equals(userRole)) {
            throw new UnauthorizedException("Only ADMIN can delete students");
        }

        studentService.deleteStudent(id);

        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully"));
    }
}