package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.response.aggregate.TeacherDailySummary;

public interface TeacherDailySummaryRepository extends JpaRepository<TeacherDailySummary, Integer>, JpaSpecificationExecutor<TeacherDailySummary> {

}

