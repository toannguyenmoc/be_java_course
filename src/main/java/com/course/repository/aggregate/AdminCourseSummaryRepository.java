package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.response.aggregate.AdminCourseSummary;

public interface AdminCourseSummaryRepository extends JpaRepository<AdminCourseSummary, Integer>, JpaSpecificationExecutor<AdminCourseSummary> {
	
}
