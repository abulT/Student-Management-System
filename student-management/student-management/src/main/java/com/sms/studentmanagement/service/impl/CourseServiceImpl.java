package com.sms.studentmanagement.service.impl;

import com.sms.studentmanagement.dto.CourseDTO;
import com.sms.studentmanagement.entity.Course;
import com.sms.studentmanagement.exception.DuplicateResourceException;
import com.sms.studentmanagement.repository.CourseRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.sms.studentmanagement.service.CourseService;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class CourseServiceImpl implements CourseService {

    private final CourseRepository courseRepository;

    @Override
    public List<CourseDTO> getAllCourses() {
        return courseRepository.findAll(Sort.by("courseCode")).stream()
                .map(EntityMapper::toCourseDTO)
                .toList();
    }

    @Override
    @Transactional
    public CourseDTO createCourse(CourseDTO request) {
        String code = request.courseCode().trim().toUpperCase();
        if (courseRepository.existsByCourseCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Course already exists with code: " + code);
        }
        Course course = Course.builder()
                .courseCode(code)
                .courseName(request.courseName().trim())
                .credits(request.credits())
                .build();
        return EntityMapper.toCourseDTO(courseRepository.save(course));
    }
}
