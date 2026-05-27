package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;
import java.util.Date;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Review;

@Service
public class FReviewService {

    public static Specification<Review> filterSpec(
            String keyword,
            Integer rating,
            Integer accountId,
            Integer courseId,
            Date fromDate,
            Date toDate,
            Boolean hasParent,
            Integer courseRegistrationId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            query.distinct(true);

            if (keyword != null && !keyword.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("content")), "%" + keyword.toLowerCase() + "%"));
            }

            if (rating != null) {
                predicates.add(cb.equal(root.get("rating"), rating));
            }

            if (accountId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("account").get("id"), accountId));
            }

            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("course").get("id"), courseId));
            }

            // Lọc theo khoảng ngày tạo
            if (fromDate != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), fromDate));
            }
            if (toDate != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), toDate));
            }

            if (hasParent != null) {
                if (hasParent) {
                    predicates.add(cb.isNotNull(root.get("parent")));
                } else {
                    predicates.add(cb.isNull(root.get("parent")));
                }
            }
            if (courseRegistrationId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("id"), courseRegistrationId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
