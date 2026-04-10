package com.school.enrollment.mapper;

import com.school.enrollment.dto.EnrollmentRequestDto;
import com.school.enrollment.dto.EnrollmentResponseDto;
import com.school.enrollment.dto.EnrollmentSummaryDto;
import com.school.enrollment.entity.Enrollment;
import com.school.enrollment.entity.EnrollmentStatus;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface EnrollmentMapper {

    // Entity to Response DTO
    @Mapping(target = "studentName", ignore = true)
    @Mapping(target = "studentEmail", ignore = true)
    @Mapping(target = "courseCode", ignore = true)
    @Mapping(target = "courseName", ignore = true)
    @Mapping(target = "credits", ignore = true)
    EnrollmentResponseDto toResponseDto(Enrollment enrollment);

    // Entity to Summary DTO
    @Mapping(target = "studentName", ignore = true)
    @Mapping(target = "courseName", ignore = true)
    EnrollmentSummaryDto toSummaryDto(Enrollment enrollment);

    // Request DTO to Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "dropDate", ignore = true)
    @Mapping(target = "grade", ignore = true)
    @Mapping(target = "gradePoints", ignore = true)
    @Mapping(target = "completionDate", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "version", ignore = true)
    Enrollment toEntity(EnrollmentRequestDto requestDto);

    // Update status
    @Mapping(target = "status", source = "status")
    void updateStatus(@MappingTarget Enrollment enrollment, EnrollmentStatus status);

    // List mappings
    List<EnrollmentResponseDto> toResponseDtoList(List<Enrollment> enrollments);
    List<EnrollmentSummaryDto> toSummaryDtoList(List<Enrollment> enrollments);
}