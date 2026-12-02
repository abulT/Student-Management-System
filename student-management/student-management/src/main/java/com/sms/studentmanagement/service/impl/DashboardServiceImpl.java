package com.sms.studentmanagement.service.impl;

import com.sms.studentmanagement.dto.DashboardStatsDTO;
import com.sms.studentmanagement.entity.Department;
import com.sms.studentmanagement.repository.CourseRepository;
import com.sms.studentmanagement.repository.StudentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sms.studentmanagement.service.DashboardService;
import java.util.LinkedHashMap;
import java.util.Map;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class DashboardServiceImpl implements DashboardService {

    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    @Override
    public DashboardStatsDTO getStats() {
        // Every department is present in the response, even with zero students.
        Map<String, Long> departmentCounts = new LinkedHashMap<>();
        for (Department department : Department.values()) {
            departmentCounts.put(department.name(), 0L);
        }
        for (Object[] row : studentRepository.countStudentsByDepartment()) {
            departmentCounts.put(((Department) row[0]).name(), (Long) row[1]);
        }

        Double average = studentRepository.findAverageCgpa();
        double averageCgpa = average == null ? 0.0 : Math.round(average * 100.0) / 100.0;

        return new DashboardStatsDTO(
                studentRepository.count(),
                courseRepository.count(),
                departmentCounts,
                averageCgpa);
    }
}
