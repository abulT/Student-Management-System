package com.sms.studentmanagement.service;

import com.sms.studentmanagement.dto.CourseDTO;

import java.util.List;

public interface CourseService {

    List<CourseDTO> getAllCourses();

    CourseDTO createCourse(CourseDTO request);
}
