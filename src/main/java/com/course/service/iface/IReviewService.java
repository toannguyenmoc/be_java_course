package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.ReviewRequest;
import com.course.response.ReviewResponse;

@Service
public interface IReviewService {

    ReviewResponse create(ReviewRequest request);

    ReviewResponse delete(Integer id);

    PaginationResponse<ReviewResponse> findAll(
            Pageable pageable,
            String keyword,
            Integer rating,
            Integer accountId,
            Integer courseId,
            Date fromDate,
            Date toDate,
            Boolean hasParent,
            Integer courseRegistrationId
    );

    ReviewResponse findById(Integer id);

    ReviewResponse update(Integer id, ReviewRequest request);
    
//    List<ReviewResponse> findByCourseId(Integer courseId);

}
