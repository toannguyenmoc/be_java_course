package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Category;

@Service
public class FCategoryService {

    public static Specification<Category> filterSpec(
            String name,
            String slug,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            query.distinct(true);
            predicates.add(cb.isTrue(root.get("active")));
            
            // Lọc theo tên
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }

            // Lọc theo slug
            if (slug != null && !slug.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("slug")), "%" + slug.toLowerCase() + "%"));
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
