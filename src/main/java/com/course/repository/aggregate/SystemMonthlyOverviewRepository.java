package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.response.aggregate.SystemMonthlyOverview;

public interface SystemMonthlyOverviewRepository extends JpaRepository<SystemMonthlyOverview, Integer>, JpaSpecificationExecutor<SystemMonthlyOverview> {

}
