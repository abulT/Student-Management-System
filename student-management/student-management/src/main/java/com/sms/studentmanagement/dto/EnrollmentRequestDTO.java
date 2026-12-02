package com.sms.studentmanagement.dto;

import jakarta.validation.constraints.NotNull;

public record EnrollmentRequestDTO(
        @NotNull(message = "Student id is required")
        Long studentId,

        @NotNull(message = "Course id is required")
        Long courseId) {
}
