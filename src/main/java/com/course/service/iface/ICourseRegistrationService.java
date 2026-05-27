package com.course.service.iface;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.CourseRegistrationForCourseFreeRequest;
import com.course.response.CourseRegistrationResponse;

public interface ICourseRegistrationService {
    
    CourseRegistrationResponse findById(Integer id);
    CourseRegistrationResponse findByCourseIdAndAccountId(Integer courseId, Integer accountId);
    PaginationResponse<CourseRegistrationResponse> findAll(   
            Date fromDate,
            Date toDate,
            Integer accountIdMyCourse,
            Integer status,
            //Loc theo course
            String keyword,
            String title,
            String slug,
            Double minPrice,
            Double maxPrice,
            List<Integer> accountIds,
            List<Integer> categoryIds,
            Date createdAt,
            Date updatedAt,
            Pageable pageable);

    CourseRegistrationResponse create(Integer accountId, Integer courseId, double feePercent, String order, String paymentMethod
        , double amount, double discount, double commissionPercent, int status);

    CourseRegistrationResponse createForCourseFree(CourseRegistrationForCourseFreeRequest courseFreeRequest);

    CourseRegistrationResponse update(Integer accoutId, Integer courseId, Integer status);

}
