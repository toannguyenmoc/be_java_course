package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.CommentLesson;

@Service
public class FCommentLessonService {

    public static Specification<CommentLesson> filterSpec(
            String comment,
            Integer accountId,
            Integer lessonVideoId,
            Integer parentId,
            Date createdFrom,
            Date createdTo) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // Lọc các comment chưa bị xóa
            predicates.add(cb.isFalse(root.get("deleted")));

            query.distinct(true);

            // Lọc theo nội dung comment
            if (comment != null && !comment.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("comment")), "%" + comment.toLowerCase() + "%"));
            }

            // Lọc theo accountId
            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }

            // Lọc theo lessonVideoId
            if (lessonVideoId != null) {
                predicates.add(cb.equal(root.get("lesson").get("id"), lessonVideoId));
            }

            if (parentId != null) {
                predicates.add(cb.equal(root.get("parent").get("id"), parentId));
            } else {
                // Chỉ lấy comment cha
                predicates.add(cb.isNull(root.get("parent")));
            }

            // Lọc theo khoảng ngày tạo
            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("createdAt"), createdFrom, createdTo));
            } else if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            } else if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
