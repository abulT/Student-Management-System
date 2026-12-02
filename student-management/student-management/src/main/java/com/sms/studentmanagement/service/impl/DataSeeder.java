package com.sms.studentmanagement.service.impl;

import com.sms.studentmanagement.entity.Course;
import com.sms.studentmanagement.entity.Department;
import com.sms.studentmanagement.entity.Role;
import com.sms.studentmanagement.entity.Student;
import com.sms.studentmanagement.entity.User;
import com.sms.studentmanagement.repository.CourseRepository;
import com.sms.studentmanagement.repository.StudentRepository;
import com.sms.studentmanagement.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.CommandLineRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.List;

/** Idempotent: seeds only what is missing, so restarts never create duplicates. */
@Slf4j
@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${app.seed.admin-email:admin@college.edu}")
    private String adminEmail;

    @Value("${app.seed.admin-password:admin123}")
    private String adminPassword;

    @Override
    public void run(String... args) {
        seedAdmin();
        seedStudents();
        seedCourses();
    }

    private void seedAdmin() {
        if (userRepository.existsByEmailIgnoreCase(adminEmail)) {
            return;
        }
        userRepository.save(User.builder()
                .email(adminEmail)
                .password(passwordEncoder.encode(adminPassword))
                .role(Role.ADMIN)
                .build());
        log.info("Seeded default admin account: {}", adminEmail);
    }

    private void seedStudents() {
        if (studentRepository.count() > 0) {
            return;
        }
        studentRepository.saveAll(List.of(
                student("CSE2101", "Arjun", "Kumar", "arjun.kumar@college.edu", Department.CSE, 4, 8.72),
                student("AIDS2202", "Priya", "Sharma", "priya.sharma@college.edu", Department.AIDS, 3, 9.15),
                student("ECE2303", "Karthik", "Raja", "karthik.raja@college.edu", Department.ECE, 2, 7.84),
                student("EEE2404", "Divya", "Lakshmi", "divya.lakshmi@college.edu", Department.EEE, 1, 8.21),
                student("MECH2105", "Suresh", "Babu", "suresh.babu@college.edu", Department.MECH, 4, 7.46)));
        log.info("Seeded 5 sample students");
    }

    private void seedCourses() {
        if (courseRepository.count() > 0) {
            return;
        }
        courseRepository.saveAll(List.of(
                course("CS101", "Data Structures and Algorithms", 4),
                course("CS201", "Database Management Systems", 4),
                course("AI301", "Machine Learning", 3),
                course("EC102", "Digital Electronics", 3)));
        log.info("Seeded 4 sample courses");
    }

    private Student student(String roll, String first, String last, String email,
                            Department department, int year, double cgpa) {
        return Student.builder()
                .rollNumber(roll)
                .firstName(first)
                .lastName(last)
                .email(email)
                .department(department)
                .year(year)
                .cgpa(cgpa)
                .build();
    }

    private Course course(String code, String name, int credits) {
        return Course.builder().courseCode(code).courseName(name).credits(credits).build();
    }
}
