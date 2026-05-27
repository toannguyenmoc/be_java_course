package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.ReportCourseMapper;
import com.course.model.ReportCourse;
import com.course.payload.PaginationResponse;
import com.course.repository.ReportCourseRepository;
import com.course.request.ReportCourseRequest;
import com.course.response.ReportCourseResponse;
import com.course.service.filter.FReportCourseService;
import com.course.service.iface.IReportCourseService;

@Service
public class ReportCourseService implements IReportCourseService {

    @Autowired
    private ReportCourseRepository reportCourseRepository;

    @Autowired
    private ReportCourseMapper reportCourseMapper;

    @Override
    public ReportCourseResponse create(ReportCourseRequest request) {
        ReportCourse report = reportCourseMapper.toEntity(request);
        return reportCourseMapper.toResponse(reportCourseRepository.save(report));
    }

    @Override
    public ReportCourseResponse delete(Integer id) {
        ReportCourseResponse dto = findById(id);
        reportCourseRepository.deleteById(id);
        return dto;
    }

    @Override
    public PaginationResponse<ReportCourseResponse> findAll(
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
    ) {
        Specification<ReportCourse> spec = FReportCourseService.filterSpec(
                description,
                status,
                reportReasonId,
                accountId,
                courseId,
                createdFrom,
                createdTo,
                updatedFrom,
                updatedTo
        );

        Page<ReportCourse> pageResult = reportCourseRepository.findAll(spec, pageable);

        List<ReportCourseResponse> dtos = reportCourseMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<ReportCourseResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public ReportCourseResponse findById(Integer id) {
        ReportCourse report = reportCourseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReportCourse not found"));
        return reportCourseMapper.toResponse(report);
    }

    @Override
    public ReportCourseResponse update(Integer id, ReportCourseRequest request) {
        // đảm bảo tồn tại
        findById(id);
        ReportCourse report = reportCourseMapper.toEntity(request);
        report.setId(id);
        return reportCourseMapper.toResponse(reportCourseRepository.save(report));
    }
    
    @Override
    public ReportCourseResponse toggleStatus(Integer id) {
        ReportCourse report = reportCourseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("ReportCourse not found"));

        // Toggle 
        report.setStatus(report.getStatus() == 1 ? 0 : 1);

        reportCourseRepository.save(report);

        return reportCourseMapper.toResponse(report);
    }


}
