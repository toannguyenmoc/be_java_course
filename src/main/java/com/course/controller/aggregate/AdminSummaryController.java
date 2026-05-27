package com.course.controller.aggregate;

import com.course.response.aggregate.AdminCourseSummary;
import com.course.response.aggregate.AdminRevenueSummary;
import com.course.response.aggregate.SystemMonthlyOverview;
import com.course.response.aggregate.DailySystemSummary;
import com.course.payload.PaginationResponse;
import com.course.service.impl.aggregate.AdminSummaryService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Date;

@RestController
@RequestMapping("/api/admin/summary")
@RequiredArgsConstructor
public class AdminSummaryController {

    private final AdminSummaryService service;

    // ---------------- AdminCourseSummary ----------------
    @GetMapping("/course")
    public ResponseEntity<PaginationResponse<AdminCourseSummary>> getCourseSummary(
            @RequestParam(name = "courseTitle", required = false) String courseTitle,
            @RequestParam(name = "categoryName", required = false) String categoryName,
            @RequestParam(name = "createdBy", required = false) String createdBy,
            @RequestParam(name = "courseStatus", required = false) Boolean courseStatus,
            @RequestParam(name = "createdFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            @RequestParam(name = "completionRateMin", required = false) Double completionRateMin,
            @RequestParam(name = "teacherId", required = false) Integer teacherId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                service.findAdminCourseSummary(pageable, courseTitle, categoryName, createdBy, courseStatus, createdFrom, createdTo, completionRateMin, teacherId)
        );
    }

    // ---------------- AdminRevenueSummary ----------------
    @GetMapping("/revenue")
    public ResponseEntity<PaginationResponse<AdminRevenueSummary>> getRevenueSummary(
            @RequestParam(name = "courseTitle", required = false) String courseTitle,
            @RequestParam(name = "categoryName", required = false) String categoryName,
            @RequestParam(name = "teacherName", required = false) String teacherName,
            @RequestParam(name = "courseCreatedFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date courseCreatedFrom,
            @RequestParam(name = "courseCreatedTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date courseCreatedTo,
            @RequestParam(name = "transactionYear", required = false) Integer transactionYear,
            @RequestParam(name = "transactionMonth", required = false) Integer transactionMonth,
            @RequestParam(name = "minTotalAmount", required = false) Double minTotalAmount,
            @RequestParam(name = "maxTotalAmount", required = false) Double maxTotalAmount,
            @RequestParam(name = "teacherId", required = false) Integer teacherId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                service.findAdminRevenueSummary(pageable, courseTitle, categoryName, teacherName,
                        courseCreatedFrom, courseCreatedTo, transactionYear, transactionMonth,
                        minTotalAmount, maxTotalAmount, teacherId)
        );
    }

    // ---------------- SystemMonthlyOverview ----------------
    @GetMapping("/monthly")
    public ResponseEntity<PaginationResponse<SystemMonthlyOverview>> getSystemMonthlyOverview(
            @RequestParam(name = "reportYear", required = false) Integer reportYear,
            @RequestParam(name = "reportMonth", required = false) Integer reportMonth,
            @RequestParam(name = "minTotalTransactions", required = false) Integer minTotalTransactions,
            @RequestParam(name = "maxTotalTransactions", required = false) Integer maxTotalTransactions,
            @RequestParam(name = "minTotalAmount", required = false) Double minTotalAmount,
            @RequestParam(name = "maxTotalAmount", required = false) Double maxTotalAmount,
            @RequestParam(name = "minNewCoursesCreated", required = false) Integer minNewCoursesCreated,
            @RequestParam(name = "maxNewCoursesCreated", required = false) Integer maxNewCoursesCreated,
            @RequestParam(name = "minNewEnrollments", required = false) Integer minNewEnrollments,
            @RequestParam(name = "maxNewEnrollments", required = false) Integer maxNewEnrollments,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                service.findSystemMonthlyOverview(pageable, reportYear, reportMonth,
                        minTotalTransactions, maxTotalTransactions,
                        minTotalAmount, maxTotalAmount,
                        minNewCoursesCreated, maxNewCoursesCreated,
                        minNewEnrollments, maxNewEnrollments)
        );
    }

    // ---------------- DailySystemSummary ----------------
    @GetMapping("/daily")
    public ResponseEntity<PaginationResponse<DailySystemSummary>> getDailySystemSummary(
            @RequestParam(name = "activityFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date activityFrom,
            @RequestParam(name = "activityTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date activityTo,
            @RequestParam(name = "minTotalTransactions", required = false) Integer minTotalTransactions,
            @RequestParam(name = "maxTotalTransactions", required = false) Integer maxTotalTransactions,
            @RequestParam(name = "minTotalAmount", required = false) Double minTotalAmount,
            @RequestParam(name = "maxTotalAmount", required = false) Double maxTotalAmount,
            @RequestParam(name = "minNewCoursesCreated", required = false) Integer minNewCoursesCreated,
            @RequestParam(name = "maxNewCoursesCreated", required = false) Integer maxNewCoursesCreated,
            @RequestParam(name = "minNewEnrollments", required = false) Integer minNewEnrollments,
            @RequestParam(name = "maxNewEnrollments", required = false) Integer maxNewEnrollments,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                service.findDailySystemSummary(pageable, activityFrom, activityTo,
                        minTotalTransactions, maxTotalTransactions,
                        minTotalAmount, maxTotalAmount,
                        minNewCoursesCreated, maxNewCoursesCreated,
                        minNewEnrollments, maxNewEnrollments)
        );
    }
}
