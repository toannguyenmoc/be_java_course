package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.Category;

public interface CategoryRepository extends JpaRepository<Category, Integer>, JpaSpecificationExecutor<Category> {
    
    boolean existsBySlug(String slug);
	boolean existsBySlugAndIdNot(String slug, Integer id);
	
	int countByActiveTrue();
	
}
