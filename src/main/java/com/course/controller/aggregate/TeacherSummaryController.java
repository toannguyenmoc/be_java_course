package com.course.controller.aggregate;

import com.course.response.aggregate.TeacherMonthlyOverview;
import com.course.response.aggregate.TeacherDailySummary;
import com.course.payload.PaginationResponse;
import com.course.service.impl.aggregate.TeacherSummaryService;

import lombok.RequiredArgsConstructor;

import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/teacher/summary")
@RequiredArgsConstructor
public class TeacherSummaryController {

    private final TeacherSummaryService service;

    // ---------------- TeacherMonthlyOverview ----------------
    @GetMapping("/monthly")
    public ResponseEntity<PaginationResponse<TeacherMonthlyOverview>> getTeacherMonthlyOverview(
            @RequestParam(name = "teacherId", required = false) Integer teacherId,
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
                service.findTeacherMonthlyOverview(pageable, teacherId, reportYear, reportMonth,
                        minTotalTransactions, maxTotalTransactions,
                        minTotalAmount, maxTotalAmount,
                        minNewCoursesCreated, maxNewCoursesCreated,
                        minNewEnrollments, maxNewEnrollments)
        );
    }

    // ---------------- TeacherDailySummary ----------------
    @GetMapping("/daily")
    public ResponseEntity<PaginationResponse<TeacherDailySummary>> getTeacherDailySummary(
            @RequestParam(name = "teacherId", required = false) Integer teacherId,
            @RequestParam(name = "summaryDate", required = false) String summaryDate,
            @RequestParam(name = "minTotalTransactions", required = false) Integer minTotalTransactions,
            @RequestParam(name = "maxTotalTransactions", required = false) Integer maxTotalTransactions,
            @RequestParam(name = "minTotalAmount", required = false) Double minTotalAmount,
            @RequestParam(name = "maxTotalAmount", required = false) Double maxTotalAmount,
            @RequestParam(name = "minTotalDiscountAmount", required = false) Double minTotalDiscountAmount,
            @RequestParam(name = "maxTotalDiscountAmount", required = false) Double maxTotalDiscountAmount,
            @RequestParam(name = "minTotalStudentPaid", required = false) Double minTotalStudentPaid,
            @RequestParam(name = "maxTotalStudentPaid", required = false) Double maxTotalStudentPaid,
            @RequestParam(name = "minTotalTeacherEarned", required = false) Double minTotalTeacherEarned,
            @RequestParam(name = "maxTotalTeacherEarned", required = false) Double maxTotalTeacherEarned,
            @RequestParam(name = "minNewCoursesCreated", required = false) Integer minNewCoursesCreated,
            @RequestParam(name = "maxNewCoursesCreated", required = false) Integer maxNewCoursesCreated,
            @RequestParam(name = "minNewEnrollments", required = false) Integer minNewEnrollments,
            @RequestParam(name = "maxNewEnrollments", required = false) Integer maxNewEnrollments,
            Pageable pageable
    ) {
        return ResponseEntity.ok(
                service.findTeacherDailySummary(pageable, teacherId, summaryDate,
                        minTotalTransactions, maxTotalTransactions,
                        minTotalAmount, maxTotalAmount,
                        minTotalDiscountAmount, maxTotalDiscountAmount,
                        minTotalStudentPaid, maxTotalStudentPaid,
                        minTotalTeacherEarned, maxTotalTeacherEarned,
                        minNewCoursesCreated, maxNewCoursesCreated,
                        minNewEnrollments, maxNewEnrollments)
        );
    }
}
