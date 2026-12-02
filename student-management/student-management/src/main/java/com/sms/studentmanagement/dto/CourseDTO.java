package com.sms.studentmanagement.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseDTO(
        Long id,

        @NotBlank(message = "Course code is required")
        @Size(max = 20, message = "Course code must be at most 20 characters")
        String courseCode,

        @NotBlank(message = "Course name is required")
        @Size(max = 150, message = "Course name must be at most 150 characters")
        String courseName,

        @NotNull(message = "Credits are required")
        @Min(value = 1, message = "Credits must be between 1 and 10")
        @Max(value = 10, message = "Credits must be between 1 and 10")
        Integer credits) {
}
