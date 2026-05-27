package com.course.repository.aggregate;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.response.aggregate.CourseReportAdminResponse;

public interface CourseReportAdminRepository extends JpaRepository<CourseReportAdminResponse, Integer>, JpaSpecificationExecutor<CourseReportAdminResponse> {

}
