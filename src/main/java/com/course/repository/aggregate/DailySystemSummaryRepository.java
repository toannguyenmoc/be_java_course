package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.response.aggregate.DailySystemSummary;

public interface DailySystemSummaryRepository extends JpaRepository<DailySystemSummary, Integer>, JpaSpecificationExecutor<DailySystemSummary> {

}
