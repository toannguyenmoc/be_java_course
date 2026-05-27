package com.course.service.iface;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.ChapterFirstRequest;
import com.course.request.ChapterRequest;
import com.course.response.ChapterResponse;

public interface IChapterService {

	ChapterResponse create(ChapterRequest request);

	ChapterResponse update(Integer id, ChapterRequest request);

	ChapterResponse delete(Integer id);

	ChapterResponse findById(Integer id);

    PaginationResponse<ChapterResponse> findAll(
            Pageable pageable,
            String title,    
            Integer chapterOrder,    
            Integer courseId,
            Date createdFrom,
            Date createdTo,
            Boolean active,
            Integer accountId
    );
    
    List<ChapterResponse> findByCourseId(Integer courseId);
    ChapterResponse createFirstChapter(ChapterFirstRequest request);
    boolean isChapterOrderExists(Integer courseId, int chapterOrder);
    boolean isChapterOrderExistsForUpdate(Integer id, int courseId, int chapterOrder);
    
    List<ChapterResponse> getChaptersByCourse(Integer courseId);
    List<ChapterResponse> updateChaptersBulk(Integer courseId, List<ChapterRequest> requests);
}
