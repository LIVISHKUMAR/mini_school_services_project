package com.school.student.service.impl;

import com.school.common.exception.ResourceNotFoundException;
import com.school.common.exception.ValidationException;
import com.school.student.dto.StudentRequestDto;
import com.school.student.dto.StudentResponseDto;
import com.school.student.entity.Student;
import com.school.student.mapper.StudentMapper;
import com.school.student.repository.StudentRepository;
import com.school.student.service.StudentService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private final StudentRepository studentRepository;
    private final StudentMapper studentMapper;

    @Override
    @Transactional
    @CacheEvict(value = "students", allEntries = true)
    public StudentResponseDto createStudent(StudentRequestDto requestDto) {
        log.info("Creating new student with email: {}", requestDto.getEmail());

        // Validate email uniqueness
        if (studentRepository.existsByEmail(requestDto.getEmail())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("email", "Student with this email already exists");
            throw new ValidationException("Duplicate email", errors);
        }

        // Validate age (must be at least 5 years old)
        // This validation is handled by business logic
        // Additional business rules can be added here

        // Convert DTO to Entity
        Student student = studentMapper.toEntity(requestDto);

        // Save to database
        Student savedStudent = studentRepository.save(student);
        log.info("Student created successfully with id: {}", savedStudent.getId());

        // Return response DTO
        return studentMapper.toResponseDto(savedStudent);
    }

    @Override
    @Cacheable(value = "students", key = "#id")
    public StudentResponseDto getStudentById(Long id) {
        log.debug("Fetching student by id: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));

        return studentMapper.toResponseDto(student);
    }

    @Override
    public StudentResponseDto getStudentByEmail(String email) {
        log.debug("Fetching student by email: {}", email);

        Student student = studentRepository.findByEmail(email)
                .orElseThrow(() -> new ResourceNotFoundException("Student", "email", email));

        return studentMapper.toResponseDto(student);
    }

    @Override
    public List<StudentResponseDto> getAllStudents() {
        log.debug("Fetching all students");

        List<Student> students = studentRepository.findAll();
        return studentMapper.toResponseDtoList(students);
    }

    @Override
    public Page<StudentResponseDto> getAllStudentsPaginated(Pageable pageable) {
        log.debug("Fetching students with pagination: page={}, size={}",
                pageable.getPageNumber(), pageable.getPageSize());

        Page<Student> studentPage = studentRepository.findAll(pageable);
        return studentPage.map(studentMapper::toResponseDto);
    }

    @Override
    public List<StudentResponseDto> searchStudentsByName(String name) {
        log.debug("Searching students by name: {}", name);

        List<Student> students = studentRepository.searchByName(name);
        return studentMapper.toResponseDtoList(students);
    }

    @Override
    public List<StudentResponseDto> getActiveStudents() {
        log.debug("Fetching active students");

        List<Student> students = studentRepository.findByIsActiveTrue();
        return studentMapper.toResponseDtoList(students);
    }

    @Override
    @Transactional
    @CacheEvict(value = "students", key = "#id")
    public StudentResponseDto updateStudent(Long id, StudentRequestDto requestDto) {
        log.info("Updating student with id: {}", id);

        // Find existing student
        Student existingStudent = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));

        // Check if email is being changed and if it's already taken
        if (!existingStudent.getEmail().equals(requestDto.getEmail()) &&
                studentRepository.existsByEmail(requestDto.getEmail())) {
            Map<String, String> errors = new HashMap<>();
            errors.put("email", "Email already taken by another student");
            throw new ValidationException("Duplicate email", errors);
        }

        // Update entity fields
        studentMapper.updateEntity(existingStudent, requestDto);

        // Save updated entity
        Student updatedStudent = studentRepository.save(existingStudent);
        log.info("Student updated successfully with id: {}", id);

        return studentMapper.toResponseDto(updatedStudent);
    }

    @Override
    @Transactional
    @CacheEvict(value = "students", key = "#id")
    public void deleteStudent(Long id) {
        log.info("Deleting student with id: {}", id);

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));

        studentRepository.delete(student);
        log.info("Student deleted successfully with id: {}", id);
    }

    @Override
    @Transactional
    public void deactivateStudent(Long id) {
        log.info("Deactivating student with id: {}", id);

        int updatedCount = studentRepository.deactivateStudent(id);
        if (updatedCount == 0) {
            throw new ResourceNotFoundException("Student", id);
        }
        log.info("Student deactivated successfully with id: {}", id);
    }

    @Override
    public boolean existsByEmail(String email) {
        return studentRepository.existsByEmail(email);
    }

    @Override
    public long getActiveStudentsCount() {
        return studentRepository.countActiveStudents();
    }
}