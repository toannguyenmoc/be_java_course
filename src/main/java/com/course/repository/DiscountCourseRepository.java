package com.course.repository;

import java.util.Date;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import com.course.model.DiscountCourse;

import io.lettuce.core.dynamic.annotation.Param;

public interface DiscountCourseRepository extends JpaRepository<DiscountCourse, Integer>, JpaSpecificationExecutor<DiscountCourse> {
	
	@Query("""
		    SELECT COUNT(dc) > 0 FROM DiscountCourse dc
		    WHERE dc.course.id = :courseId
		    AND (
		        (:startDate BETWEEN dc.startDate AND dc.endDate)
		        OR (:endDate BETWEEN dc.startDate AND dc.endDate)
		        OR (dc.startDate BETWEEN :startDate AND :endDate)
		    )
		""")
		boolean existsConflict(@Param("courseId") Integer courseId,
		                       @Param("startDate") Date startDate,
		                       @Param("endDate") Date endDate);

}
