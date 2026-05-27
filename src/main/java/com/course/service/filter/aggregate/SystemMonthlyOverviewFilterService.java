package com.course.service.filter.aggregate;

import com.course.response.aggregate.SystemMonthlyOverview;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class SystemMonthlyOverviewFilterService {

    public static Specification<SystemMonthlyOverview> filterSpec(
            Integer reportYear,
            Integer reportMonth,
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

            // Filter theo năm
            if (reportYear != null) {
                predicates.add(cb.equal(root.get("reportYear"), reportYear));
            }

            // Filter theo tháng
            if (reportMonth != null) {
                predicates.add(cb.equal(root.get("reportMonth"), reportMonth));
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

            // Filter số lượng học viên đăng ký mới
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
