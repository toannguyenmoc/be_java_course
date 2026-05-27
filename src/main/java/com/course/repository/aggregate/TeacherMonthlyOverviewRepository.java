package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.response.aggregate.TeacherMonthlyOverview;

public interface TeacherMonthlyOverviewRepository extends JpaRepository<TeacherMonthlyOverview, Integer>, JpaSpecificationExecutor<TeacherMonthlyOverview> {

}
