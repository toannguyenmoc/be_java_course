package com.course.service.iface;

import java.util.Date;
import java.util.List;

import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.ApproveCourseRequest;
import com.course.request.BlockCourseRequest;
import com.course.request.CourseFirstRequest;
import com.course.request.CourseRequest;
import com.course.response.ChapterResponse;
import com.course.response.CourseResponse;
import com.course.response.aggregate.CourseDetailsResponse;

import org.springframework.data.domain.Pageable;

@Service
public interface ICourseService {
	
    CourseResponse create(CourseRequest request);

    CourseResponse delete(Integer id);

    PaginationResponse<CourseResponse> findAll(
            Pageable pageable,
            String keyword,
            String title,
            String slug,
            Double minPrice,
            Double maxPrice,
            List<Integer> accountIds,
            List<Integer> categoryIds,
            Date createdAt,
            Date updatedAt,
            Boolean active,
            List<Integer> approvalStatus
    );

    CourseResponse findById(Integer id);

    CourseResponse update(Integer id, CourseRequest request);
    
    CourseDetailsResponse findDetailsById(Integer id);
    
    CourseResponse createFirstCourse(CourseFirstRequest request);
    
    boolean checkSlug(String slug, Integer categoryId);
    
    boolean checkSlugForUpdate(String slug, Integer courseId, Integer categoryId);

    CourseResponse approvalClient(Integer courseId, Integer approvalStatus);
    
    CourseResponse approvalAdmin(Integer courseId, ApproveCourseRequest request);

    List<ChapterResponse> checkChapter(Integer courseId);
    
    void blockCourse(Integer courseId, BlockCourseRequest request);

    CourseResponse cloneCourse(Integer courseId);
}
