package com.sms.studentmanagement.dto;

import com.sms.studentmanagement.entity.Department;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record StudentRequestDTO(
        @NotBlank(message = "Roll number is required")
        @Size(max = 30, message = "Roll number must be at most 30 characters")
        String rollNumber,

        @NotBlank(message = "First name is required")
        @Size(max = 50, message = "First name must be at most 50 characters")
        String firstName,

        @NotBlank(message = "Last name is required")
        @Size(max = 50, message = "Last name must be at most 50 characters")
        String lastName,

        @NotBlank(message = "Email is required")
        @Email(message = "Email must be valid")
        @Size(max = 100, message = "Email must be at most 100 characters")
        String email,

        @NotNull(message = "Department is required (CSE, AIDS, ECE, EEE, MECH)")
        Department department,

        @NotNull(message = "Year is required")
        @Min(value = 1, message = "Year must be between 1 and 4")
        @Max(value = 4, message = "Year must be between 1 and 4")
        Integer year,

        @NotNull(message = "CGPA is required")
        @DecimalMin(value = "0.0", message = "CGPA must be between 0.0 and 10.0")
        @DecimalMax(value = "10.0", message = "CGPA must be between 0.0 and 10.0")
        Double cgpa) {
}
