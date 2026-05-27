package com.course.service.iface;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.LikeCommentLessonRequest;
import com.course.response.LikeCommentLessonResponse;

public interface ILikeCommentLessonService {
    LikeCommentLessonResponse create(LikeCommentLessonRequest request);

    LikeCommentLessonResponse update(Integer id, LikeCommentLessonRequest request);

    LikeCommentLessonResponse delete(Integer id);

    LikeCommentLessonResponse findById(Integer id);

    PaginationResponse<LikeCommentLessonResponse> findAll(
            Pageable pageable,
            Integer accountId,
            List<Integer> commentLessonId
    );
}
