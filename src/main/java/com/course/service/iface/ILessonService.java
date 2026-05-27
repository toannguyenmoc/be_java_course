package com.course.service.iface;

import java.util.List;

import org.springframework.data.domain.Pageable;
import com.course.payload.PaginationResponse;
import com.course.request.LessonRequest;
import com.course.response.LessonResponse;

public interface ILessonService {

    LessonResponse create(LessonRequest request);

    LessonResponse update(Integer id, LessonRequest request);

    LessonResponse delete(Integer id);

    LessonResponse findById(Integer id);

    PaginationResponse<LessonResponse> findAll(
            Pageable pageable,
            String title,
            String description, 
            List<Integer> chapterId,
            Boolean active,
            Integer lessonOrder,
            Integer accountId
    );
}
