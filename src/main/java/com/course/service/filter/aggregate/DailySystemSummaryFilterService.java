package com.course.service.filter.aggregate;

import com.course.response.aggregate.DailySystemSummary;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

@Service
public class DailySystemSummaryFilterService {

    public static Specification<DailySystemSummary> filterSpec(
            Date activityFrom,
            Date activityTo,
            Integer minTotalTransactions,
            Integer maxTotalTransactions,
            Double minTotalAmount,
            Double maxTotalAmount,
            Integer minNewCoursesCreated,
            Integer maxNewCoursesCreated,
            Integer minNewEnrollments,
            Integer maxNewEnrollments
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            // Filter theo ngày hoạt động
            if (activityFrom != null && activityTo != null) {
                predicates.add(cb.between(root.get("activityDate"), activityFrom, activityTo));
            } else if (activityFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("activityDate"), activityFrom));
            } else if (activityTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("activityDate"), activityTo));
            }

            // Filter tổng giao dịch
            if (minTotalTransactions != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalTransactions"), minTotalTransactions));
            }
            if (maxTotalTransactions != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalTransactions"), maxTotalTransactions));
            }

            // Filter tổng doanh thu
            if (minTotalAmount != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalAmount"), minTotalAmount));
            }
            if (maxTotalAmount != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalAmount"), maxTotalAmount));
            }

            // Filter số khóa học mới
            if (minNewCoursesCreated != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("newCoursesCreated"), minNewCoursesCreated));
            }
            if (maxNewCoursesCreated != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("newCoursesCreated"), maxNewCoursesCreated));
            }

            // Filter số lượng đăng ký mới
            if (minNewEnrollments != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("newEnrollments"), minNewEnrollments));
            }
            if (maxNewEnrollments != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("newEnrollments"), maxNewEnrollments));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
