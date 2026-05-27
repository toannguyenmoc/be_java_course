package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.QuizAccount;

import jakarta.persistence.criteria.Predicate;

@Service
public class FQuizAccountService {
    
    /**
     * Tạo Specification động để lọc QuizAccount theo nhiều điều kiện
     * @param totalCorrect  số câu đúng
     * @param totalWrong    số câu sai
     * @param completed     trạng thái hoàn thành (true/false)
     * @param quizId        id của quiz
     * @param accountId     id của account
     * @return Specification<QuizAccount> để truyền vào repository
     */
    public static Specification<QuizAccount> filterSpec(
            Integer totalCorrect,
            Integer totalWrong,
            Boolean completed,
            Integer quizId,
            Integer teacherAccountId,
            Integer studentAccountId
    ) {
        return (root, query, cb) -> {
            // Danh sách chứa các điều kiện lọc (predicates)
            List<Predicate> predicates = new ArrayList<>();
            
            query.distinct(true);
            
            predicates.add(cb.isFalse(root.get("quiz").get("course").get("deleted")));

            if (teacherAccountId != null) {
                predicates.add(cb.equal(root.get("quiz").get("course").get("account").get("id"), teacherAccountId));
            }
            
            // Lọc theo số câu đúng
            if (totalCorrect != null)
                predicates.add(cb.equal(root.get("totalCorrect"), totalCorrect));

            // Lọc theo số câu sai
            if (totalWrong != null)
                predicates.add(cb.equal(root.get("totalWrong"), totalWrong));

            // Lọc theo trạng thái hoàn thành (true/false)
            if (completed != null)
                predicates.add(cb.equal(root.get("completed"), completed));

            // Lọc theo quizId
            if (quizId != null)
                predicates.add(cb.equal(root.get("quiz").get("id"), quizId));

            // Lọc theo accountId
            if (studentAccountId != null)
                predicates.add(cb.equal(root.get("account").get("id"), studentAccountId));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
