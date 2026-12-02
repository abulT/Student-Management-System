package com.sms.studentmanagement.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import com.sms.studentmanagement.entity.Department;

import java.time.LocalDateTime;
import java.util.List;

/**
 * "enrollments" is only populated for single-student responses; it is omitted from list responses.
 */
@JsonInclude(JsonInclude.Include.NON_NULL)
public record StudentResponseDTO(
        Long id,
        String rollNumber,
        String firstName,
        String lastName,
        String email,
        Department department,
        Integer year,
        Double cgpa,
        LocalDateTime createdAt,
        List<EnrollmentResponseDTO> enrollments) {
}
