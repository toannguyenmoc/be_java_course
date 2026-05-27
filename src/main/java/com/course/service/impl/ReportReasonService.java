package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.ReportReasonMapper;
import com.course.model.ReportReason;
import com.course.payload.PaginationResponse;
import com.course.repository.ReportReasonRepository;
import com.course.request.ReportReasonRequest;
import com.course.response.ReportReasonResponse;
import com.course.service.filter.FReportReasonService;
import com.course.service.iface.IReportReasonService;

@Service
public class ReportReasonService implements IReportReasonService {

    @Autowired
    private ReportReasonRepository reportReasonRepository;

    @Autowired
    private ReportReasonMapper reportReasonMapper;

    @Override
    public ReportReasonResponse create(ReportReasonRequest request) {
        ReportReason entity = reportReasonMapper.toEntity(request);
        return reportReasonMapper.toResponse(reportReasonRepository.save(entity));
    }

    @Override
    public ReportReasonResponse update(Integer id, ReportReasonRequest request) {
        // đảm bảo tồn tại
        findById(id);
        ReportReason entity = reportReasonMapper.toEntity(request);
        entity.setId(id);
        return reportReasonMapper.toResponse(reportReasonRepository.save(entity));
    }

    @Override
    public ReportReasonResponse delete(Integer id) {
        ReportReasonResponse dto = findById(id);
        reportReasonRepository.deleteById(id);
        return dto;
    }

    @Override
    public ReportReasonResponse findById(Integer id) {
        ReportReason entity = reportReasonRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy lý do báo cáo với id = " + id));
        return reportReasonMapper.toResponse(entity);
    }

    @Override
    public PaginationResponse<ReportReasonResponse> findAll(
            Pageable pageable,
            String reason,
            Boolean active,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    ) {
        Specification<ReportReason> spec = FReportReasonService.filterSpec(
                reason, active, createdFrom, createdTo, updatedFrom, updatedTo
        );

        Page<ReportReason> pageResult = reportReasonRepository.findAll(spec, pageable);
        List<ReportReasonResponse> dtos = reportReasonMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<ReportReasonResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
}
