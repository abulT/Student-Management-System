package com.sms.studentmanagement.repository;

import com.sms.studentmanagement.entity.Department;
import com.sms.studentmanagement.entity.Student;
import jakarta.persistence.criteria.Expression;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

/**
 * Dynamic filter/search predicates for {@link Student}.
 * Every argument is optional; null/blank values are ignored.
 */
public final class StudentSpecifications {

    private static final char ESCAPE = '!';

    private StudentSpecifications() {
    }

    public static Specification<Student> withFilters(Department department, Integer year, String query) {
        return (root, criteriaQuery, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            if (department != null) {
                predicates.add(cb.equal(root.get("department"), department));
            }
            if (year != null) {
                predicates.add(cb.equal(root.get("year"), year));
            }
            if (query != null && !query.isBlank()) {
                String pattern = "%" + escapeLike(query.trim().toLowerCase()) + "%";
                Expression<String> fullName = cb.lower(
                        cb.concat(cb.concat(root.<String>get("firstName"), " "), root.<String>get("lastName")));

                predicates.add(cb.or(
                        cb.like(cb.lower(root.<String>get("firstName")), pattern, ESCAPE),
                        cb.like(cb.lower(root.<String>get("lastName")), pattern, ESCAPE),
                        cb.like(cb.lower(root.<String>get("rollNumber")), pattern, ESCAPE),
                        cb.like(fullName, pattern, ESCAPE)));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    private static String escapeLike(String value) {
        return value
                .replace("!", "!!")
                .replace("%", "!%")
                .replace("_", "!_");
    }
}
