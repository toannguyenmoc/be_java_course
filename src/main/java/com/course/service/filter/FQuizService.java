package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Quiz;

import jakarta.persistence.criteria.Predicate;

@Service
public class FQuizService {
    public static Specification<Quiz> filterSpec(
            String title,
            Integer courseId,
            Integer accountId
         ) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            query.distinct(true);
            
            predicates.add(cb.isFalse(root.get("course").get("deleted")));

            if (accountId != null) {
                predicates.add(cb.equal(root.get("course").get("account").get("id"), accountId));
            }

            if (title != null && !title.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("title")), "%" + title.toLowerCase() + "%"));
            }

            if (courseId != null) {
                predicates.add(cb.equal(root.get("course").get("id"), courseId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

}
