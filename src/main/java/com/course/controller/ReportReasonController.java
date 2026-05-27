package com.course.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.request.ReportReasonRequest;
import com.course.response.ReportReasonResponse;
import com.course.payload.PaginationResponse;
import com.course.service.iface.IReportReasonService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/report-reasons")
public class ReportReasonController {

    @Autowired
    private IReportReasonService iReportReasonService;

    // Lấy danh sách lý do báo cáo có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<ReportReasonResponse>> getFilteredReportReasons(
            @RequestParam(name = "reason", required = false) String reason,
            @RequestParam(name = "active", required = false) Boolean active,
            @RequestParam(name = "createdFrom", required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            @RequestParam(name = "updatedFrom", required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedFrom,
            @RequestParam(name = "updatedTo", required = false) 
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedTo,
            Pageable pageable
    ) {
        return ResponseEntity.ok(iReportReasonService.findAll(
                pageable, reason, active, createdFrom, createdTo, updatedFrom, updatedTo
        ));
    }

    // Lấy chi tiết 1 lý do báo cáo
    @GetMapping("/{id}")
    public ResponseEntity<ReportReasonResponse> getReportReasonById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iReportReasonService.findById(id));
    }

    // Tạo mới lý do báo cáo
    @PostMapping
    public ResponseEntity<ReportReasonResponse> createReportReason(@Valid @RequestBody ReportReasonRequest request) {
        return ResponseEntity.ok(iReportReasonService.create(request));
    }

    // Cập nhật lý do báo cáo
    @PutMapping("/{id}")
    public ResponseEntity<ReportReasonResponse> updateReportReason(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ReportReasonRequest request
    ) {
        return ResponseEntity.ok(iReportReasonService.update(id, request));
    }

    // Xóa lý do báo cáo
    @DeleteMapping("/{id}")
    public ResponseEntity<ReportReasonResponse> deleteReportReason(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iReportReasonService.delete(id));
    }
}
