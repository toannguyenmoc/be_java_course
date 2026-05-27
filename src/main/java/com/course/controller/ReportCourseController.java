package com.course.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.request.ReportCourseRequest;
import com.course.response.ReportCourseResponse;
import com.course.payload.PaginationResponse;
import com.course.service.iface.IReportCourseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/report-courses")
public class ReportCourseController {

    @Autowired
    private IReportCourseService iReportCourseService;

    // Lấy danh sách report courses có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<ReportCourseResponse>> getFilteredReportCourses(
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "reportReasonId", required = false) Integer reportReasonId,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            @RequestParam(name = "courseId", required = false) Integer courseId,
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
        return ResponseEntity.ok(iReportCourseService.findAll(
                pageable, description, status, reportReasonId,
                accountId, courseId, createdFrom, createdTo,
                updatedFrom, updatedTo
        ));
    }

    // Lấy chi tiết 1 report
    @GetMapping("/{id}")
    public ResponseEntity<ReportCourseResponse> getReportCourseById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iReportCourseService.findById(id));
    }

    // Tạo mới report
    @PostMapping
    public ResponseEntity<ReportCourseResponse> createReportCourse(@Valid @RequestBody ReportCourseRequest request) {
        return ResponseEntity.ok(iReportCourseService.create(request));
    }

    // Cập nhật report
    @PutMapping("/{id}") 
    public ResponseEntity<ReportCourseResponse> updateReportCourse(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ReportCourseRequest request
    ) {
        return ResponseEntity.ok(iReportCourseService.update(id, request));
    }

    // Xóa report
    @DeleteMapping("/{id}")
    public ResponseEntity<ReportCourseResponse> deleteReportCourse(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iReportCourseService.delete(id));
    }
}
