package com.course.service.iface;

import java.util.Date;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.ReportReasonRequest;
import com.course.response.ReportReasonResponse;

@Service
public interface IReportReasonService {
    
    ReportReasonResponse create(ReportReasonRequest request);

    ReportReasonResponse update(Integer id, ReportReasonRequest request);

    ReportReasonResponse delete(Integer id);

    ReportReasonResponse findById(Integer id);

    PaginationResponse<ReportReasonResponse> findAll(
            Pageable pageable,
            String reason,
            Boolean active,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    );
}
