package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.ReportReason;

@Service
public class FReportReasonService {

    public static Specification<ReportReason> filterSpec(
            String reason,
            Boolean active,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            query.distinct(true); // tránh duplicate khi join sau này

            // Lọc theo reason 
            if (reason != null && !reason.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("reason")), "%" + reason.toLowerCase() + "%"));
            }

            // Lọc theo trạng thái active
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            // Lọc theo khoảng ngày tạo
            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("createdAt"), createdFrom, createdTo));
            }

            // Lọc theo khoảng ngày cập nhật
            if (updatedFrom != null && updatedTo != null) {
                predicates.add(cb.between(root.get("updatedAt"), updatedFrom, updatedTo));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
