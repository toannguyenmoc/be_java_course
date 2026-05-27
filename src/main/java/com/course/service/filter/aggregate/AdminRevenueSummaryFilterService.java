package com.course.service.filter.aggregate;

import com.course.response.aggregate.AdminRevenueSummary;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class AdminRevenueSummaryFilterService {

    public static Specification<AdminRevenueSummary> filterSpec(
            String courseTitle,
            String categoryName,
            String teacherName,
            Date courseCreatedFrom,
            Date courseCreatedTo,
            Integer transactionYear,
            Integer transactionMonth,
            Double minTotalAmount,
            Double maxTotalAmount,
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

            if (teacherName != null && !teacherName.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("teacherName")), "%" + teacherName.toLowerCase() + "%"));
            }

            if (courseCreatedFrom != null && courseCreatedTo != null) {
                predicates.add(cb.between(root.get("courseCreatedDate"), courseCreatedFrom, courseCreatedTo));
            } else if (courseCreatedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("courseCreatedDate"), courseCreatedFrom));
            } else if (courseCreatedTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("courseCreatedDate"), courseCreatedTo));
            }

            if (transactionYear != null) {
                predicates.add(cb.equal(root.get("transactionYear"), transactionYear));
            }

            if (transactionMonth != null) {
                predicates.add(cb.equal(root.get("transactionMonth"), transactionMonth));
            }

            if (minTotalAmount != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalAmount"), minTotalAmount));
            }

            if (maxTotalAmount != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalAmount"), maxTotalAmount));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
