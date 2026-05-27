package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.QuizDetailAccount;

import jakarta.persistence.criteria.Predicate;

@Service
public class FQuizDetailAccountService {
    
    /**
     *
     * @param answers       nội dung câu trả lời (string, có thể tìm kiếm tương đối bằng LIKE)
     * @param result        kết quả trả lời (true/false)
     * @param questionId    id của câu hỏi
     * @param quizAccountId id của QuizAccount
     * @return Specification<QuizDetailAccount>
     */
    public static Specification<QuizDetailAccount> filterSpec(
            String answers,
            Boolean result,
            Integer questionId,
            Integer quizAccountId,
            Integer accountId) {

        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            query.distinct(true);
            
            predicates.add(cb.isFalse(root.get("question").get("quiz").get("course").get("deleted")));

            if (accountId != null) {
                predicates.add(cb.equal(root.get("question").get("quiz").get("course").get("account").get("id"), accountId));
            }
            
            // Lọc theo câu trả lời (answers)
            if (answers != null && !answers.isBlank()) {
                predicates.add(
                    cb.like(cb.lower(root.get("answers")), "%" + answers.toLowerCase() + "%")
                );
            }

            // Lọc theo kết quả (result: true/false)
            if (result != null) {
                predicates.add(cb.equal(root.get("result"), result));
            }

            // Lọc theo questionId
            if (questionId != null) {
                predicates.add(cb.equal(root.get("question").get("id"), questionId));
            }

            //Lọc theo quizAccountId
            if (quizAccountId != null) {
                predicates.add(cb.equal(root.get("quizAccount").get("id"), quizAccountId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
