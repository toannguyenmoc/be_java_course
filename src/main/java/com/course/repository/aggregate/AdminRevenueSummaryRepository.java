package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.response.aggregate.AdminRevenueSummary;

public interface AdminRevenueSummaryRepository extends JpaRepository<AdminRevenueSummary, Integer>, JpaSpecificationExecutor<AdminRevenueSummary> {

}
