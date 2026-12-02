package com.sms.studentmanagement.service.impl;

import com.sms.studentmanagement.dto.PageResponse;
import com.sms.studentmanagement.dto.StudentRequestDTO;
import com.sms.studentmanagement.dto.StudentResponseDTO;
import com.sms.studentmanagement.entity.Department;
import com.sms.studentmanagement.entity.Student;
import com.sms.studentmanagement.exception.DuplicateResourceException;
import com.sms.studentmanagement.exception.ResourceNotFoundException;
import com.sms.studentmanagement.repository.EnrollmentRepository;
import com.sms.studentmanagement.repository.StudentRepository;
import com.sms.studentmanagement.repository.StudentSpecifications;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sms.studentmanagement.service.StudentService;
import java.util.List;
import java.util.Set;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StudentServiceImpl implements StudentService {

    private static final Set<String> SORTABLE_FIELDS = Set.of(
            "id", "rollNumber", "firstName", "lastName", "email", "department", "year", "cgpa", "createdAt");
    private static final int MAX_PAGE_SIZE = 100;

    private final StudentRepository studentRepository;
    private final EnrollmentRepository enrollmentRepository;

    @Override
    public PageResponse<StudentResponseDTO> getAllStudents(Department department, Integer year, String query,
                                                           int page, int size, String sortBy, String direction) {
        String sortField = SORTABLE_FIELDS.contains(sortBy) ? sortBy : "id";
        Sort.Direction sortDirection = "desc".equalsIgnoreCase(direction) ? Sort.Direction.DESC : Sort.Direction.ASC;

        Sort sort = Sort.by(sortDirection, sortField);
        if (!"id".equals(sortField)) {
            sort = sort.and(Sort.by(Sort.Direction.ASC, "id")); // stable pagination
        }
        Pageable pageable = PageRequest.of(Math.max(page, 0), Math.min(Math.max(size, 1), MAX_PAGE_SIZE), sort);

        Page<StudentResponseDTO> result = studentRepository
                .findAll(StudentSpecifications.withFilters(department, year, query), pageable)
                .map(EntityMapper::toStudentResponse);
        return PageResponse.from(result);
    }

    @Override
    public StudentResponseDTO getStudentById(Long id) {
        Student student = findStudent(id);
        return EntityMapper.toStudentResponse(student, enrollmentRepository.findByStudentIdWithCourse(id));
    }

    @Override
    @Transactional
    public StudentResponseDTO createStudent(StudentRequestDTO request) {
        String rollNumber = request.rollNumber().trim().toUpperCase();
        String email = request.email().trim().toLowerCase();

        if (studentRepository.existsByRollNumberIgnoreCase(rollNumber)) {
            throw new DuplicateResourceException("Student already exists with roll number: " + rollNumber);
        }
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new DuplicateResourceException("Student already exists with email: " + email);
        }

        Student student = Student.builder()
                .rollNumber(rollNumber)
                .firstName(request.firstName().trim())
                .lastName(request.lastName().trim())
                .email(email)
                .department(request.department())
                .year(request.year())
                .cgpa(request.cgpa())
                .build();

        return EntityMapper.toStudentResponse(studentRepository.save(student), List.of());
    }

    @Override
    @Transactional
    public StudentResponseDTO updateStudent(Long id, StudentRequestDTO request) {
        Student student = findStudent(id);
        String rollNumber = request.rollNumber().trim().toUpperCase();
        String email = request.email().trim().toLowerCase();

        if (studentRepository.existsByRollNumberIgnoreCaseAndIdNot(rollNumber, id)) {
            throw new DuplicateResourceException("Another student already has roll number: " + rollNumber);
        }
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new DuplicateResourceException("Another student already has email: " + email);
        }

        student.setRollNumber(rollNumber);
        student.setFirstName(request.firstName().trim());
        student.setLastName(request.lastName().trim());
        student.setEmail(email);
        student.setDepartment(request.department());
        student.setYear(request.year());
        student.setCgpa(request.cgpa());

        Student saved = studentRepository.save(student);
        return EntityMapper.toStudentResponse(saved, enrollmentRepository.findByStudentIdWithCourse(id));
    }

    @Override
    @Transactional
    public void deleteStudent(Long id) {
        studentRepository.delete(findStudent(id)); // enrollments removed via cascade
    }

    private Student findStudent(Long id) {
        return studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student", id));
    }
}
