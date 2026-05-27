package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.DiscountCourse;

@Service
public class FDiscountCourseService {

    public static Specification<DiscountCourse> filterSpec(
            Integer discountId,
            Integer courseId,
            Integer quantity,
            Date createdFrom,
            Date createdTo,
            Boolean active,
            Integer accountId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);
            
            predicates.add(cb.isFalse(root.get("course").get("deleted")));

            // lọc theo discountId
            if (discountId != null) {
                predicates.add(cb.equal(root.get("discount").get("id"), discountId));
            }

            // lọc theo courseId
            if (courseId != null) {
                predicates.add(cb.equal(root.get("course").get("id"), courseId));
            }

            // lọc theo số lượng
            if (quantity != null) {
                predicates.add(cb.equal(root.get("quantity"), quantity));
            }

            // lọc theo accountId (giảng viên của khóa học)
            if (accountId != null) {
                predicates.add(cb.equal(root.get("course").get("account").get("id"), accountId));
            }

            // lọc theo ngày tạo
            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("discount").get("createdAt"), createdFrom, createdTo));
            } else if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("discount").get("createdAt"), createdFrom));
            } else if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("discount").get("createdAt"), createdTo));
            }

            // lọc theo trạng thái mã giảm giá
            if (active != null) {
                predicates.add(cb.equal(root.get("discount").get("active"), active));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
