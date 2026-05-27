package com.course.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;

import com.course.model.Chapter;

public interface ChapterRepository extends JpaRepository<Chapter, Integer>, JpaSpecificationExecutor<Chapter> {
	
	List<Chapter> findByCourseId(Integer courseId);
	boolean existsByCourseIdAndChapterOrder(Integer courseId, int chapterOrder);
	boolean existsByCourseIdAndChapterOrderAndIdNot(int courseId, int chapterOrder, Integer id);

	boolean existsByIdAndCourse_Account_Id(Integer chapterId, Integer accountId);
	
	List<Chapter> findByCourseIdOrderByChapterOrderAsc(Integer courseId);
	
    List<Chapter> findByCourseIdAndActiveTrueOrderByChapterOrder(Integer courseId);
    
    int countByCourseIdAndActiveTrue(Integer courseId);

}
