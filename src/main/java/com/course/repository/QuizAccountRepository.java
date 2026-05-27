package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.QuizAccount;

public interface QuizAccountRepository extends JpaRepository<QuizAccount, Integer>, JpaSpecificationExecutor<QuizAccount> {
    
}
