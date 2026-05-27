package com.course.service.filter.aggregate;

import com.course.response.aggregate.AdminCourseSummary;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AdminCourseSummaryFilterService {

    public static Specification<AdminCourseSummary> filterSpec(
            String courseTitle,
            String categoryName,
            String createdBy,
            Boolean courseStatus,
            Date createdFrom,
            Date createdTo,
            Double completionRateMin, 
            Integer teacherId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            if (teacherId != null) {
                predicates.add(cb.equal(root.get("teacherId"), teacherId));
            }
            
            if (courseTitle != null && !courseTitle.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("courseTitle")), "%" + courseTitle.toLowerCase() + "%"));
            }

            if (categoryName != null && !categoryName.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("categoryName")), categoryName.toLowerCase()));
            }

            if (createdBy != null && !createdBy.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("createdBy")), "%" + createdBy.toLowerCase() + "%"));
            }

            if (courseStatus != null) {
                predicates.add(cb.equal(root.get("courseStatus"), courseStatus));
            }

            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("createdDate"), createdFrom, createdTo));
            } else if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdDate"), createdFrom));
            } else if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdDate"), createdTo));
            }

            if (completionRateMin != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("completionRate"), completionRateMin));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
