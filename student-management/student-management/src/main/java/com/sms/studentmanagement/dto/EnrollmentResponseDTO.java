package com.sms.studentmanagement.dto;

import java.time.LocalDate;

public record EnrollmentResponseDTO(
        Long id,
        Long studentId,
        String studentName,
        Long courseId,
        String courseCode,
        String courseName,
        Integer credits,
        LocalDate enrolledDate,
        String grade) {
}
