package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.QuizDetailAccount;

public interface QuizDetailAccountRepository extends JpaRepository<QuizDetailAccount, Integer>, JpaSpecificationExecutor<QuizDetailAccount> {
    int countByQuizAccountIdAndResultIsTrue(Integer quizAccountId);
    int countByQuizAccountId(Integer quizAccountId);

}
