package com.sms.studentmanagement.repository;

import com.sms.studentmanagement.entity.Enrollment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long> {

    boolean existsByStudentIdAndCourseId(Long studentId, Long courseId);

    @Query("""
            SELECT e FROM Enrollment e
            JOIN FETCH e.course
            WHERE e.student.id = :studentId
            ORDER BY e.enrolledDate DESC, e.id DESC
            """)
    List<Enrollment> findByStudentIdWithCourse(@Param("studentId") Long studentId);
}
