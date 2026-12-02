package com.sms.studentmanagement.service.impl;

import com.sms.studentmanagement.dto.EnrollmentRequestDTO;
import com.sms.studentmanagement.dto.EnrollmentResponseDTO;
import com.sms.studentmanagement.dto.GradeUpdateDTO;
import com.sms.studentmanagement.entity.Course;
import com.sms.studentmanagement.entity.Enrollment;
import com.sms.studentmanagement.entity.Student;
import com.sms.studentmanagement.exception.DuplicateResourceException;
import com.sms.studentmanagement.exception.ResourceNotFoundException;
import com.sms.studentmanagement.repository.CourseRepository;
import com.sms.studentmanagement.repository.EnrollmentRepository;
import com.sms.studentmanagement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sms.studentmanagement.service.EnrollmentService;

import java.time.LocalDate;

@Service
@RequiredArgsConstructor
@Transactional
public class EnrollmentServiceImpl implements EnrollmentService {

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    public EnrollmentResponseDTO enrollStudent(EnrollmentRequestDTO request) {
        Student student = studentRepository.findById(request.studentId())
                .orElseThrow(() -> new ResourceNotFoundException("Student", request.studentId()));
        Course course = courseRepository.findById(request.courseId())
                .orElseThrow(() -> new ResourceNotFoundException("Course", request.courseId()));

        if (enrollmentRepository.existsByStudentIdAndCourseId(student.getId(), course.getId())) {
            throw new DuplicateResourceException("Student " + student.getRollNumber()
                    + " is already enrolled in course " + course.getCourseCode());
        }

        Enrollment enrollment = Enrollment.builder()
                .student(student)
                .course(course)
                .enrolledDate(LocalDate.now())
                .build();
        return EntityMapper.toEnrollmentResponse(enrollmentRepository.save(enrollment));
    }

    @Override
    public EnrollmentResponseDTO updateGrade(Long enrollmentId, GradeUpdateDTO request) {
        Enrollment enrollment = enrollmentRepository.findById(enrollmentId)
                .orElseThrow(() -> new ResourceNotFoundException("Enrollment", enrollmentId));
        enrollment.setGrade(request.grade().trim());
        return EntityMapper.toEnrollmentResponse(enrollmentRepository.save(enrollment));
    }
}
