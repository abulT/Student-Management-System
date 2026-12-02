package com.sms.studentmanagement.service;

import com.sms.studentmanagement.dto.EnrollmentRequestDTO;
import com.sms.studentmanagement.dto.EnrollmentResponseDTO;
import com.sms.studentmanagement.dto.GradeUpdateDTO;

public interface EnrollmentService {

    EnrollmentResponseDTO enrollStudent(EnrollmentRequestDTO request);

    EnrollmentResponseDTO updateGrade(Long enrollmentId, GradeUpdateDTO request);
}
