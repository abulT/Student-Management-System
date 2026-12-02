package com.sms.studentmanagement.service.impl;

import com.sms.studentmanagement.dto.CourseDTO;
import com.sms.studentmanagement.dto.EnrollmentResponseDTO;
import com.sms.studentmanagement.dto.StudentResponseDTO;
import com.sms.studentmanagement.entity.Course;
import com.sms.studentmanagement.entity.Enrollment;
import com.sms.studentmanagement.entity.Student;

import java.util.List;

/** Entity -> DTO mapping. Must be called inside a transaction (lazy associations). */
final class EntityMapper {

    private EntityMapper() {
    }

    static StudentResponseDTO toStudentResponse(Student s) {
        return toStudentResponse(s, null);
    }

    static StudentResponseDTO toStudentResponse(Student s, List<Enrollment> enrollments) {
        List<EnrollmentResponseDTO> enrollmentDtos = enrollments == null
                ? null
                : enrollments.stream().map(EntityMapper::toEnrollmentResponse).toList();
        return new StudentResponseDTO(
                s.getId(),
                s.getRollNumber(),
                s.getFirstName(),
                s.getLastName(),
                s.getEmail(),
                s.getDepartment(),
                s.getYear(),
                s.getCgpa(),
                s.getCreatedAt(),
                enrollmentDtos);
    }

    static EnrollmentResponseDTO toEnrollmentResponse(Enrollment e) {
        Student student = e.getStudent();
        Course course = e.getCourse();
        return new EnrollmentResponseDTO(
                e.getId(),
                student.getId(),
                student.getFirstName() + " " + student.getLastName(),
                course.getId(),
                course.getCourseCode(),
                course.getCourseName(),
                course.getCredits(),
                e.getEnrolledDate(),
                e.getGrade());
    }

    static CourseDTO toCourseDTO(Course c) {
        return new CourseDTO(c.getId(), c.getCourseCode(), c.getCourseName(), c.getCredits());
    }
}
