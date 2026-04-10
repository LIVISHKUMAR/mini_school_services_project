package com.school.enrollment.client.fallback;

import com.school.enrollment.client.StudentClient;
import com.school.enrollment.client.dto.StudentDto;
import com.school.enrollment.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StudentClientFallback implements StudentClient {

    @Override
    public StudentDto getStudentById(Long id) {
        log.error("Student Service is unavailable! Cannot fetch student with id: {}", id);
        throw new ServiceUnavailableException("Student Service is currently unavailable. Please try again later.");
    }

    @Override
    public StudentDto getStudentByEmail(String email) {
        log.error("Student Service is unavailable! Cannot fetch student with email: {}", email);
        throw new ServiceUnavailableException("Student Service is currently unavailable. Please try again later.");
    }

    @Override
    public boolean checkStudentExists(Long id) {
        log.error("Student Service is unavailable! Cannot check if student exists: {}", id);
        throw new ServiceUnavailableException("Student Service is currently unavailable. Please try again later.");
    }

    @Override
    public Long getAllStudentsCount() {
        log.error("Student Service is unavailable! Cannot get students count");
        throw new ServiceUnavailableException("Student Service is currently unavailable. Please try again later.");
    }
}