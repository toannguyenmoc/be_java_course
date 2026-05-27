package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.ReportReason;

public interface ReportReasonRepository extends JpaRepository<ReportReason, Integer>, JpaSpecificationExecutor<ReportReason> {

}
