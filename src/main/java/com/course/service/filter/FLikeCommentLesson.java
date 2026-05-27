package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.course.model.LikeCommentLesson;

import jakarta.persistence.criteria.Predicate;

public class FLikeCommentLesson {
    public static Specification<LikeCommentLesson> filterSpec(
            Integer accountId,
            List<Integer> commentLessonId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            // lọc theo accountId
            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }

            // lọc theo commentLessonId
            if (commentLessonId != null && !commentLessonId.isEmpty()) {
                predicates.add(root.get("commentLesson").get("id").in(commentLessonId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
