package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.ReportCourse;

public interface ReportCourseRepository extends JpaRepository<ReportCourse, Integer>, JpaSpecificationExecutor<ReportCourse> {

}
