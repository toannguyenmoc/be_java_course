package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.TransactionLog;

public interface TransactionLogRepository extends JpaRepository<TransactionLog, Integer>, JpaSpecificationExecutor<TransactionLog> {

	boolean existsByAccountIdAndStatus(Integer accountId, int status);
}
