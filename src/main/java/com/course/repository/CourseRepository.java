package com.course.repository;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.course.model.Course;

public interface CourseRepository extends JpaRepository<Course, Integer>, JpaSpecificationExecutor<Course> {

	@Query("SELECT cr.course.id, COUNT(cr.id) " + "FROM CourseRegistration cr " + "WHERE cr.course.id IN :courseIds "
			+ "GROUP BY cr.course.id")
	List<Object[]> getStudentTotals(@Param("courseIds") List<Integer> courseIds);

	@Query("SELECT c.course.id, COUNT(c.id) " + "FROM Chapter c " + "WHERE c.course.id IN :courseIds "
			+ "GROUP BY c.course.id")
	List<Object[]> getChapterTotals(@Param("courseIds") List<Integer> courseIds);

	@Query("""
		    SELECT 
		        (SELECT COUNT(cr) FROM CourseRegistration cr WHERE cr.course.id = :courseId),
		        (SELECT COUNT(c)  FROM Chapter c WHERE c.course.id = :courseId AND c.active = true),
		        (SELECT COUNT(l)  FROM Lesson l WHERE l.chapter.course.id = :courseId AND l.chapter.active = true),
		        (SELECT COUNT(q)  FROM Quiz q WHERE q.course.id = :courseId),
		        (SELECT COALESCE(AVG(r.rating), 0) FROM Review r WHERE r.courseRegistration.course.id = :courseId)
		    FROM Course co
		    WHERE co.id = :courseId
		""")
		List<Object[]> getCourseStats(@Param("courseId") Integer courseId);

	boolean existsBySlug(String slug);

	boolean existsBySlugAndIdNot(String slug, Integer id);

	boolean existsBySlugAndCategoryId(String slug, Integer categoryId);

	boolean existsBySlugAndCategoryIdAndIdNot(String slug, Integer categoryId, Integer id);

	boolean existsByIdAndAccount_Id(Integer courseId, Integer accountId);

	@Query(value = """
			    SELECT c.id AS courseId,
			           COUNT(DISTINCT cr.id) AS totalStudents,
			           COUNT(DISTINCT ch.id) AS totalChapters,
			           COUNT(DISTINCT l.id) AS totalLessons,
			           COUNT(DISTINCT q.id) AS totalQuizes,
			           COALESCE(AVG(CONVERT(float, r.rating)), 0) AS avgRating
			    FROM courses c
			    LEFT JOIN course_registrations cr ON cr.course_id = c.id
			    LEFT JOIN chapters ch ON ch.course_id = c.id AND ch.active = 1
			    LEFT JOIN lessons l ON l.chapter_id = ch.id
			    LEFT JOIN quizes q ON q.course_id = c.id
			    LEFT JOIN reviews r ON r.course_registration_id = cr.id
			    WHERE c.id IN (:courseIds)
			    GROUP BY c.id
			""", nativeQuery = true)
	List<Object[]> getCourseStats(@Param("courseIds") List<Integer> courseIds);

	@Query("SELECT MIN(c.price) FROM Course c WHERE c.id IN :ids")
	Double findMinPriceByCourseIds(@Param("ids") List<Integer> ids);
}
