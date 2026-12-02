package com.sms.studentmanagement.controller;

import com.sms.studentmanagement.dto.EnrollmentRequestDTO;
import com.sms.studentmanagement.dto.EnrollmentResponseDTO;
import com.sms.studentmanagement.dto.GradeUpdateDTO;
import com.sms.studentmanagement.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/enrollments")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
@Tag(name = "Enrollments", description = "ADMIN only")
public class EnrollmentController {

    private final EnrollmentService enrollmentService;

    @PostMapping
    @Operation(summary = "Enroll a student in a course")
    public ResponseEntity<EnrollmentResponseDTO> enroll(@Valid @RequestBody EnrollmentRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(enrollmentService.enrollStudent(request));
    }

    @PatchMapping("/{id}/grade")
    @Operation(summary = "Assign or update the grade of an enrollment")
    public ResponseEntity<EnrollmentResponseDTO> updateGrade(@PathVariable("id") Long id,
                                                             @Valid @RequestBody GradeUpdateDTO request) {
        return ResponseEntity.ok(enrollmentService.updateGrade(id, request));
    }
}
