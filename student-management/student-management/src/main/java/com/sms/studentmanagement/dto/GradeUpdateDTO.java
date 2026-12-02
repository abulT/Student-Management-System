package com.sms.studentmanagement.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record GradeUpdateDTO(
        @NotBlank(message = "Grade is required")
        @Pattern(regexp = "^(O|A\\+|A|B\\+|B|C|D|F)$",
                message = "Grade must be one of: O, A+, A, B+, B, C, D, F")
        String grade) {
}
