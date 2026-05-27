package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.ReportCourse;

@Service
public class FReportCourseService {

    public static Specification<ReportCourse> filterSpec(
            String description,
            Integer status,
            Integer reportReasonId,
            Integer accountId,
            Integer courseId,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            query.distinct(true);

            // Lọc theo description
            if (description != null && !description.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase() + "%"));
            }

            // Lọc theo status
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            // Lọc theo reportReason
            if (reportReasonId != null) {
                predicates.add(cb.equal(root.get("reportReason").get("id"), reportReasonId));
            }

            // Lọc theo account
            if (accountId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("account").get("id"), accountId));
            }

            // Lọc theo course
            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("course").get("id"), courseId));
            }

            // Lọc theo khoảng ngày tạo
            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("createdAt"), createdFrom, createdTo));
            } else if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            } else if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }

            // Lọc theo khoảng ngày cập nhật
            if (updatedFrom != null && updatedTo != null) {
                predicates.add(cb.between(root.get("updatedAt"), updatedFrom, updatedTo));
            } else if (updatedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("updatedAt"), updatedFrom));
            } else if (updatedTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("updatedAt"), updatedTo));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
