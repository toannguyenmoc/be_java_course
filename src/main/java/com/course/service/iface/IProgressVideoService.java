package com.course.service.iface;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.ProgressVideoRequest;
import com.course.response.ProgressVideoResponse;

@Service
public interface IProgressVideoService {

    ProgressVideoResponse create(ProgressVideoRequest request);

    ProgressVideoResponse delete(Integer id);

    PaginationResponse<ProgressVideoResponse> findAll(
            Pageable pageable,
            Integer accountId,
            List<Integer> lessonVideoId,
            Date startedAt,
            Date completedAt,
            Boolean status,
            Integer minWatchedDuration,
            Integer maxWatchedDuration
    );

    ProgressVideoResponse findById(Integer id);

    ProgressVideoResponse update(Integer id, ProgressVideoRequest request);
}
