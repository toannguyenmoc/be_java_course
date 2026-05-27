package com.course.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.course.model.CommentLesson;

public interface CommentLessonRepository extends JpaRepository<CommentLesson, Integer>, JpaSpecificationExecutor<CommentLesson> {
	
	@Query("SELECT c.id, COUNT(l.id) " +
		       "FROM CommentLesson c " +
		       "LEFT JOIN c.likeCommentLessons l " +
		       "WHERE c.id IN :commentIds " +
		       "GROUP BY c.id")
	List<Object[]> getTotalLikesByComments(@Param("commentIds") List<Integer> commentIds);

}
