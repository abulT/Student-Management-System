package com.sms.studentmanagement.service;

import com.sms.studentmanagement.dto.PageResponse;
import com.sms.studentmanagement.dto.StudentRequestDTO;
import com.sms.studentmanagement.dto.StudentResponseDTO;
import com.sms.studentmanagement.entity.Department;

public interface StudentService {

    PageResponse<StudentResponseDTO> getAllStudents(Department department, Integer year, String query,
                                                    int page, int size, String sortBy, String direction);

    StudentResponseDTO getStudentById(Long id);

    StudentResponseDTO createStudent(StudentRequestDTO request);

    StudentResponseDTO updateStudent(Long id, StudentRequestDTO request);

    void deleteStudent(Long id);
}
