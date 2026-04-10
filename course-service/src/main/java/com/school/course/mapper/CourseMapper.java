package com.school.course.mapper;

import com.school.course.dto.CourseRequestDto;
import com.school.course.dto.CourseResponseDto;
import com.school.course.dto.CourseSummaryDto;
import com.school.course.entity.Course;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE,
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseMapper {

    // Entity to Response DTO
    @Mapping(target = "availableSeats", expression = "java(course.getAvailableSeats())")
    @Mapping(target = "isAvailable", expression = "java(course.isActive())")
    CourseResponseDto toResponseDto(Course course);

    // Entity to Summary DTO
    @Mapping(target = "availableSeats", expression = "java(course.getAvailableSeats())")
    @Mapping(target = "status", expression = "java(course.getStatus().name())")
    CourseSummaryDto toSummaryDto(Course course);

    // Request DTO to Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "currentEnrollment", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "isActive", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Course toEntity(CourseRequestDto requestDto);

    // Update existing entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "courseCode", ignore = true) // Course code cannot be changed
    @Mapping(target = "currentEnrollment", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    void updateEntity(@MappingTarget Course course, CourseRequestDto requestDto);

    // List mappings
    List<CourseResponseDto> toResponseDtoList(List<Course> courses);
    List<CourseSummaryDto> toSummaryDtoList(List<Course> courses);
}