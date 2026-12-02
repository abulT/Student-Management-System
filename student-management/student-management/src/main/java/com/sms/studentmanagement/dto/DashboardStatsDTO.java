package com.sms.studentmanagement.dto;

import java.util.Map;

public record DashboardStatsDTO(
        long totalStudents,
        long totalCourses,
        Map<String, Long> departmentWiseCount,
        double averageCgpa) {
}
