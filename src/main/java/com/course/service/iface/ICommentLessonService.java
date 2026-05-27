package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.CommentLessonRequest;
import com.course.response.CommentLessonResponse;

public interface ICommentLessonService {

    CommentLessonResponse create(CommentLessonRequest request);
    
    CommentLessonResponse update(Integer id, CommentLessonRequest request);
    
    CommentLessonResponse delete(Integer id);
    
    CommentLessonResponse findById(Integer id);

    PaginationResponse<CommentLessonResponse> findAll(
            Pageable pageable,
            String comment,
            Integer accountId,
            Integer lessonVideoId,
            Integer parentId,
            Date createdFrom,
            Date createdTo
    );
}
