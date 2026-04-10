package com.school.attendance.client.fallback;

import com.school.attendance.client.StudentClient;
import com.school.attendance.client.dto.StudentDto;
import com.school.attendance.exception.ServiceUnavailableException;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

@Slf4j
@Component
public class StudentClientFallback implements StudentClient {

    @Override
    public StudentDto getStudentById(Long id) {
        log.error("Student Service unavailable! Cannot fetch student: {}", id);
        throw new ServiceUnavailableException("Student Service is currently unavailable");
    }

    @Override
    public boolean checkStudentExists(Long id) {
        log.error("Student Service unavailable! Cannot check student: {}", id);
        throw new ServiceUnavailableException("Student Service is currently unavailable");
    }
}