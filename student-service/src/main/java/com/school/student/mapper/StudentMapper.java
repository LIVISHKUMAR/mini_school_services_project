package com.school.student.mapper;

import com.school.student.dto.StudentRequestDto;
import com.school.student.dto.StudentResponseDto;
import com.school.student.entity.Student;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface StudentMapper {

    // Entity to Response DTO
    @Mapping(target = "fullName", expression = "java(student.getFullName())")
    StudentResponseDto toResponseDto(Student student);

    // Request DTO to Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "studentCode", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    Student toEntity(StudentRequestDto requestDto);

    // Update existing entity from request DTO
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)  // Email cannot be updated
    @Mapping(target = "studentCode", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    void updateEntity(@MappingTarget Student student, StudentRequestDto requestDto);

    // List mapping
    List<StudentResponseDto> toResponseDtoList(List<Student> students);
}