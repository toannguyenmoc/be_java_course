package com.course.service.impl.aggregate;

import java.util.Date;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.repository.aggregate.AdminCourseSummaryRepository;
import com.course.repository.aggregate.AdminRevenueSummaryRepository;
import com.course.repository.aggregate.SystemMonthlyOverviewRepository;
import com.course.repository.aggregate.DailySystemSummaryRepository;

import com.course.response.aggregate.AdminCourseSummary;
import com.course.response.aggregate.AdminRevenueSummary;
import com.course.response.aggregate.SystemMonthlyOverview;
import com.course.response.aggregate.DailySystemSummary;

import com.course.service.filter.aggregate.AdminCourseSummaryFilterService;
import com.course.service.filter.aggregate.AdminRevenueSummaryFilterService;
import com.course.service.filter.aggregate.SystemMonthlyOverviewFilterService;
import com.course.service.filter.aggregate.DailySystemSummaryFilterService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class AdminSummaryService {

    private final AdminCourseSummaryRepository adminCourseRepo;
    private final AdminRevenueSummaryRepository adminRevenueRepo;
    private final SystemMonthlyOverviewRepository systemMonthlyRepo;
    private final DailySystemSummaryRepository dailySystemRepo;

    // ---------------- AdminCourseSummary ----------------
    public PaginationResponse<AdminCourseSummary> findAdminCourseSummary(
            Pageable pageable,
            String courseTitle,
            String categoryName,
            String createdBy,
            Boolean courseStatus,
            Date createdFrom,
            Date createdTo,
            Double completionRateMin,
            Integer teacherId
    ) {
        Specification<AdminCourseSummary> spec = AdminCourseSummaryFilterService.filterSpec(
                courseTitle, categoryName, createdBy, courseStatus, createdFrom, createdTo, completionRateMin, teacherId
        );

        Page<AdminCourseSummary> pageResult = adminCourseRepo.findAll(spec, pageable);

        return PaginationResponse.<AdminCourseSummary>builder()
                .data(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    // ---------------- AdminRevenueSummary ----------------
    public PaginationResponse<AdminRevenueSummary> findAdminRevenueSummary(
            Pageable pageable,
            String courseTitle,
            String categoryName,
            String teacherName,
            Date courseCreatedFrom,
            Date courseCreatedTo,
            Integer transactionYear,
            Integer transactionMonth,
            Double minTotalAmount,
            Double maxTotalAmount,
            Integer teacherId
    ) {
        Specification<AdminRevenueSummary> spec = AdminRevenueSummaryFilterService.filterSpec(
                courseTitle, categoryName, teacherName, courseCreatedFrom, courseCreatedTo,
                transactionYear, transactionMonth, minTotalAmount, maxTotalAmount, teacherId
        );

        Page<AdminRevenueSummary> pageResult = adminRevenueRepo.findAll(spec, pageable);
        
        return PaginationResponse.<AdminRevenueSummary>builder()
                .data(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    // ---------------- SystemMonthlyOverview ----------------
    public PaginationResponse<SystemMonthlyOverview> findSystemMonthlyOverview(
            Pageable pageable,
            Integer reportYear,
            Integer reportMonth,
            Integer minTotalTransactions,
            Integer maxTotalTransactions,
            Double minTotalAmount,
            Double maxTotalAmount,
            Integer minNewCoursesCreated,
            Integer maxNewCoursesCreated,
            Integer minNewEnrollments,
            Integer maxNewEnrollments
    ) {
        Specification<SystemMonthlyOverview> spec = SystemMonthlyOverviewFilterService.filterSpec(
                reportYear, reportMonth, minTotalTransactions, maxTotalTransactions,
                minTotalAmount, maxTotalAmount, minNewCoursesCreated, maxNewCoursesCreated,
                minNewEnrollments, maxNewEnrollments
        );

        Page<SystemMonthlyOverview> pageResult = systemMonthlyRepo.findAll(spec, pageable);

        return PaginationResponse.<SystemMonthlyOverview>builder()
                .data(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    // ---------------- DailySystemSummary ----------------
    public PaginationResponse<DailySystemSummary> findDailySystemSummary(
            Pageable pageable,
            Date activityFrom,
            Date activityTo,
            Integer minTotalTransactions,
            Integer maxTotalTransactions,
            Double minTotalAmount,
            Double maxTotalAmount,
            Integer minNewCoursesCreated,
            Integer maxNewCoursesCreated,
            Integer minNewEnrollments,
            Integer maxNewEnrollments
    ) {
        Specification<DailySystemSummary> spec = DailySystemSummaryFilterService.filterSpec(
                activityFrom, activityTo, minTotalTransactions, maxTotalTransactions,
                minTotalAmount, maxTotalAmount, minNewCoursesCreated, maxNewCoursesCreated,
                minNewEnrollments, maxNewEnrollments
        );

        Page<DailySystemSummary> pageResult = dailySystemRepo.findAll(spec, pageable);

        return PaginationResponse.<DailySystemSummary>builder()
                .data(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
}
