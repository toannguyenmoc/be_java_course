package com.course.service.filter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Course;

@Service
public class FCourseService {
	
    public static Specification<Course> filterSpec(
            String keyword,
            String title,
            String slug,
            Double minPrice,
            Double maxPrice,
            List<Integer> accountIds,
            List<Integer> categoryIds,
            Date createdAt,
            Date updatedAt,
            Boolean active,
            List<Integer> approvalStatus
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // tránh duplicate khi sau này có join
            query.distinct(true);

            predicates.add(cb.isFalse(root.get("deleted")));
            
            // Lọc theo title
            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }

            // Lọc theo slug
            if (slug != null && !slug.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("slug")), "%" + slug.toLowerCase() + "%"));
            }

            // Lọc theo keyword (title, description, shortDescription)
            if (keyword != null && !keyword.isBlank()) {
                Predicate titlePredicate = cb.like(cb.lower(root.get("title")), "%" + keyword.toLowerCase() + "%");
                Predicate descPredicate = cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%");
                Predicate shortDescPredicate = cb.like(cb.lower(root.get("shortDescription")), "%" + keyword.toLowerCase() + "%");
                predicates.add(cb.or(titlePredicate, descPredicate, shortDescPredicate));
            }

            // Lọc theo khoảng giá
            if (minPrice != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("price"), minPrice));
            }
            if (maxPrice != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("price"), maxPrice));
            }
            
            if (categoryIds != null && !categoryIds.isEmpty()) {
                predicates.add(root.get("category").get("id").in(categoryIds));
            }
            
            if (accountIds != null && !accountIds.isEmpty()) {
                predicates.add(root.get("account").get("id").in(accountIds));
            }

            // Lọc theo ngày tạo (trong cùng ngày)
            if (createdAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(createdAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdAt));
                predicates.add(cb.lessThan(root.get("createdAt"), nextDay));
            }

            // Lọc theo ngày cập nhật (trong cùng ngày)
            if (updatedAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(updatedAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("updatedAt"), updatedAt));
                predicates.add(cb.lessThan(root.get("updatedAt"), nextDay));
            }

            // Lọc theo trạng thái active
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            // Lọc theo trạng thái duyệt khóa học
            if (approvalStatus != null && !approvalStatus.isEmpty()) {
                predicates.add(root.get("approvalStatus").in(approvalStatus));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
