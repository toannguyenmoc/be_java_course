package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Chapter;

@Service
public class FChapterService {

    public static Specification<Chapter> filterSpec(
            String title,
            Integer courseId,
            Integer chapterOrder,
            Date createdFrom,
            Date createdTo,
            Boolean active,
            Integer accountId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);
            
            predicates.add(cb.isFalse(root.get("course").get("deleted")));
            predicates.add(cb.isTrue(root.get("active")));

            if (accountId != null) {
                predicates.add(cb.equal(root.get("course").get("account").get("id"), accountId));
            }
            
            // lọc theo title
            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }

            // lọc theo courseId (FK)
            if (courseId != null) {
                predicates.add(cb.equal(root.get("course").get("id"), courseId));
            }

            // lọc theo lessonOrder
            if (chapterOrder != null) {
                predicates.add(cb.equal(root.get("chapterOrder"), chapterOrder));
            }

            // lọc theo khoảng ngày tạo
            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("createdAt"), createdFrom, createdTo));
            } else if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            } else if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }

            // lọc theo trạng thái
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
