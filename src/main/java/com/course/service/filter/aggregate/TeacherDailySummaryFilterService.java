package com.course.service.filter.aggregate;

import com.course.response.aggregate.TeacherDailySummary;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

@Service
public class TeacherDailySummaryFilterService {

    public static Specification<TeacherDailySummary> filterSpec(
            Integer teacherId,
            String summaryDate,
            Integer minTotalTransactions,
            Integer maxTotalTransactions,
            Double minTotalAmount,
            Double maxTotalAmount,
            Double minTotalDiscountAmount,
            Double maxTotalDiscountAmount,
            Double minTotalStudentPaid,
            Double maxTotalStudentPaid,
            Double minTotalTeacherEarned,
            Double maxTotalTeacherEarned,
            Integer minNewCoursesCreated,
            Integer maxNewCoursesCreated,
            Integer minNewEnrollments,
            Integer maxNewEnrollments
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            // Filter theo giảng viên
            if (teacherId != null) {
                predicates.add(cb.equal(root.get("teacherId"), teacherId));
            }

            // Filter theo ngày
            if (summaryDate != null) {
                predicates.add(cb.equal(root.get("summaryDate"), summaryDate));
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

            // Filter tổng tiền giảm giá
            if (minTotalDiscountAmount != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalDiscountAmount"), minTotalDiscountAmount));
            }
            if (maxTotalDiscountAmount != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalDiscountAmount"), maxTotalDiscountAmount));
            }

            // Filter tổng tiền học viên trả
            if (minTotalStudentPaid != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalStudentPaid"), minTotalStudentPaid));
            }
            if (maxTotalStudentPaid != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalStudentPaid"), maxTotalStudentPaid));
            }

            // Filter tổng tiền giảng viên nhận
            if (minTotalTeacherEarned != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("totalTeacherEarned"), minTotalTeacherEarned));
            }
            if (maxTotalTeacherEarned != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("totalTeacherEarned"), maxTotalTeacherEarned));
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
