package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Answer;

import jakarta.persistence.criteria.Predicate;

@Service
public class FAnswerService {

    /**
     * Trả về Specification để filter Answer theo title, correct, questionId
     * @param title      tìm kiếm title (contains, case-insensitive)
     * @param correct    filter theo đúng/sai
     * @param questionId filter theo id của Question
     * @return Specification<Answer>
     */
    public static Specification<Answer> filterSpec(String title, Boolean correct, Integer questionId, Integer accountId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            query.distinct(true);
            
            predicates.add(cb.isFalse(root.get("question").get("quiz").get("course").get("deleted")));

            if (accountId != null) {
                predicates.add(cb.equal(root.get("question").get("quiz").get("course").get("account").get("id"), accountId));
            }

            // Filter theo title (like, không phân biệt hoa thường)
            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }

            // Filter theo correct
            if (correct != null) {
                predicates.add(cb.equal(root.get("correct"), correct));
            }

            // Filter theo questionId (nested object)
            if (questionId != null) {
                predicates.add(cb.equal(root.get("question").get("id"), questionId));
            }

            // Gom tất cả predicate bằng AND
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
