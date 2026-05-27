package com.course.service.filter;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;

import com.course.model.Question;

import jakarta.persistence.criteria.Predicate;

@Service
public class FQuestionService {
    public static Specification<Question> filterSpec(
            String keyword,
            String title,
            String content,
            Boolean status,
            Integer quizId,
            Integer accountId
            ) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            query.distinct(true);
            
            predicates.add(criteriaBuilder.isFalse(root.get("quiz").get("course").get("deleted")));

            if (accountId != null) {
                predicates.add(criteriaBuilder.equal(root.get("quiz").get("course").get("account").get("id"), accountId));
            }

            // Keyword search trên title và content
            if (keyword != null && !keyword.isEmpty()) {
                String pattern = "%" + keyword.toLowerCase() + "%";
                Predicate p = criteriaBuilder.or(
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("title")), pattern),
                        criteriaBuilder.like(criteriaBuilder.lower(root.get("content")), pattern));
                predicates.add(p);
            }

            // Filter theo title
            if (title != null && !title.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("title"), title));
            }

            // Filter theo content
            if (content != null && !content.isEmpty()) {
                predicates.add(criteriaBuilder.equal(root.get("content"), content));
            }

            // Filter theo status
            if (status != null) {
                predicates.add(criteriaBuilder.equal(root.get("status"), status));
            }

            // Filter theo quizId (nested object)
            if (quizId != null) {
                predicates.add(criteriaBuilder.equal(root.get("quiz").get("id"), quizId));
            }

            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }
}
