package com.school.student.service;

import com.school.student.dto.StudentRequestDto;
import com.school.student.dto.StudentResponseDto;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface StudentService {

    // Create operations
    StudentResponseDto createStudent(StudentRequestDto requestDto);

    // Read operations
    StudentResponseDto getStudentById(Long id);
    StudentResponseDto getStudentByEmail(String email);
    List<StudentResponseDto> getAllStudents();
    Page<StudentResponseDto> getAllStudentsPaginated(Pageable pageable);

    // Search operations
    List<StudentResponseDto> searchStudentsByName(String name);
    List<StudentResponseDto> getActiveStudents();

    // Update operations
    StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto);

    // Delete operations (soft delete)
    void deleteStudent(Long id);
    void deactivateStudent(Long id);

    // Business validations
    boolean existsByEmail(String email);
    long getActiveStudentsCount();
}