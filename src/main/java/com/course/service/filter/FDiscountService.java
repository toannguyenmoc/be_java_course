package com.course.service.filter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Discount;

import jakarta.persistence.criteria.Predicate;

@Service
public class FDiscountService {

    public static Specification<Discount> filterSpec(
            String title,
            String discountCode,
            String description,
            Double discountPercent,
            Date startDate,
            Date endDate,
            Date createdAt,
            Date updatedAt,
            Boolean active,
            Integer accountId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);
            
            predicates.add(cb.isFalse(root.get("defaultDiscount")));

            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }

            if (discountCode != null && !discountCode.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("discountCode")), discountCode.toLowerCase()));
            }

            if (description != null && !description.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase() + "%"));
            }

            if (discountPercent != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("discountPercent"), discountPercent));
            }

            if (startDate != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(startDate);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("startDate"), startDate));
                predicates.add(cb.lessThan(root.get("startDate"), nextDay));
            }

            if (endDate != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(endDate);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("endDate"), endDate));
                predicates.add(cb.lessThan(root.get("endDate"), nextDay));
            }

            if (createdAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(createdAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdAt));
                predicates.add(cb.lessThan(root.get("createdAt"), nextDay));
            }

            if (updatedAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(updatedAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("updatedAt"), updatedAt));
                predicates.add(cb.lessThan(root.get("updatedAt"), nextDay));
            }

            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
