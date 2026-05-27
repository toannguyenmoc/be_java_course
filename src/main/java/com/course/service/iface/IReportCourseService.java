package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.ReportCourseRequest;
import com.course.response.ReportCourseResponse;

@Service
public interface IReportCourseService {

    ReportCourseResponse create(ReportCourseRequest request);

    ReportCourseResponse delete(Integer id);

    PaginationResponse<ReportCourseResponse> findAll(
            Pageable pageable,
            String description,
            Integer status,
            Integer reportReasonId,
            Integer accountId,
            Integer courseId,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    );

    ReportCourseResponse findById(Integer id);

    ReportCourseResponse update(Integer id, ReportCourseRequest request);
    
    ReportCourseResponse toggleStatus(Integer id);
    
}
