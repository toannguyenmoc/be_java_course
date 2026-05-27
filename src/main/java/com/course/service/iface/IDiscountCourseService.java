package com.course.service.iface;

import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.DiscountCourseRequest;
import com.course.response.DiscountCourseResponse;

@Service
public interface IDiscountCourseService {
    List<DiscountCourseResponse> createMany(List<DiscountCourseRequest> requests);
    DiscountCourseResponse update(Integer id, DiscountCourseRequest request);
    DiscountCourseResponse delete(Integer id);
    DiscountCourseResponse findById(Integer id);
    PaginationResponse<DiscountCourseResponse> findAll(
        Pageable pageable,
        Integer discountId,
        Integer courseId,
        Integer quantity,
        java.util.Date createdFrom,
        java.util.Date createdTo,
        Boolean active,
        Integer accountId
    );
}

