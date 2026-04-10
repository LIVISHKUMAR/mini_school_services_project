package com.school.attendance.mapper;

import com.school.attendance.dto.AttendanceRequestDto;
import com.school.attendance.dto.AttendanceResponseDto;
import com.school.attendance.entity.Attendance;
import org.mapstruct.*;

import java.util.List;

@Mapper(componentModel = "spring",
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
public interface AttendanceMapper {

    // Entity to Response DTO
    @Mapping(target = "studentName", ignore = true)
    @Mapping(target = "studentEmail", ignore = true)
    @Mapping(target = "courseCode", ignore = true)
    @Mapping(target = "courseName", ignore = true)
    @Mapping(target = "markedByName", ignore = true)
    AttendanceResponseDto toResponseDto(Attendance attendance);

    // Request DTO to Entity
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "markedBy", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    Attendance toEntity(AttendanceRequestDto requestDto);

    // List mappings
    List<AttendanceResponseDto> toResponseDtoList(List<Attendance> attendances);
}
