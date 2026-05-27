package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.Review;

public interface ReviewRepository extends JpaRepository<Review, Integer>, JpaSpecificationExecutor<Review> {
	
//	@Query("SELECT DISTINCT r FROM Review r " +
//	           "LEFT JOIN FETCH r.children " +
//	           "WHERE r.course.id = :courseId")
//	List<Review> findByCourseIdWithChildren(@Param("courseId") Integer courseId);
}
