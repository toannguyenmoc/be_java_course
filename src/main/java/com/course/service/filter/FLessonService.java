package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Lesson;

@Service
public class FLessonService {

    public static Specification<Lesson> filterSpec(
            String title,
            String description,
            List<Integer> chapterId,
            Boolean active,
            Integer lessonOrder,
            Integer accountId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true); // tránh duplicate khi join
            
            predicates.add(cb.isFalse(root.get("chapter").get("course").get("deleted")));

            if (accountId != null) {
                predicates.add(cb.equal(root.get("chapter").get("course").get("account").get("id"), accountId));
            }

            // Lọc theo title
            if (title != null && !title.isBlank()) {
                String keyword = "%" + title.toLowerCase() + "%";
                predicates.add(cb.or(
                    cb.like(cb.lower(root.get("title")), keyword),
                    cb.like(cb.lower(root.get("description")), keyword)
                ));
            }

            // Lọc theo lessonId
            if (chapterId != null && !chapterId.isEmpty()) {
                predicates.add(root.get("chapter").get("id").in(chapterId));
            }

            // Lọc theo trạng thái active
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            // Lọc theo thứ tự video
            if (lessonOrder != null) {
                predicates.add(cb.equal(root.get("lessonOrder"), lessonOrder));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
