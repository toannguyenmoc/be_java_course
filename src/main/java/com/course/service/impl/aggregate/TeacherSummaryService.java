package com.course.service.impl.aggregate;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.repository.aggregate.TeacherDailySummaryRepository;
import com.course.repository.aggregate.TeacherMonthlyOverviewRepository;
import com.course.response.aggregate.TeacherDailySummary;
import com.course.response.aggregate.TeacherMonthlyOverview;
import com.course.service.filter.aggregate.TeacherDailySummaryFilterService;
import com.course.service.filter.aggregate.TeacherMonthlyOverviewFilterService;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TeacherSummaryService {

    private final TeacherMonthlyOverviewRepository teacherMonthlyRepo;
    private final TeacherDailySummaryRepository teacherDailyRepo;

    public PaginationResponse<TeacherMonthlyOverview> findTeacherMonthlyOverview(
            Pageable pageable,
            Integer teacherId,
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
        Specification<TeacherMonthlyOverview> spec = TeacherMonthlyOverviewFilterService.filterSpec(
                teacherId, reportYear, reportMonth,
                minTotalTransactions, maxTotalTransactions,
                minTotalAmount, maxTotalAmount,
                minNewCoursesCreated, maxNewCoursesCreated,
                minNewEnrollments, maxNewEnrollments
        );

        Page<TeacherMonthlyOverview> pageResult = teacherMonthlyRepo.findAll(spec, pageable);

        return PaginationResponse.<TeacherMonthlyOverview>builder()
                .data(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    public PaginationResponse<TeacherDailySummary> findTeacherDailySummary(
            Pageable pageable,
            Integer teacherId,
            String summaryDate,
            Integer minTotalTransactions,
            Integer maxTotalTransactions,
            Double minTotalAmount,
            Double maxTotalAmount,
            Double minTotalDiscountAmount,
            Double maxTotalDiscountAmount,
            Double minTotalStudentPaid,
            Double maxTotalStudentPaid,
            Double minTotalTeacherEarned,
            Double maxTotalTeacherEarned,
            Integer minNewCoursesCreated,
            Integer maxNewCoursesCreated,
            Integer minNewEnrollments,
            Integer maxNewEnrollments
    ) {
        Specification<TeacherDailySummary> spec = TeacherDailySummaryFilterService.filterSpec(
                teacherId, summaryDate,
                minTotalTransactions, maxTotalTransactions,
                minTotalAmount, maxTotalAmount,
                minTotalDiscountAmount, maxTotalDiscountAmount,
                minTotalStudentPaid, maxTotalStudentPaid,
                minTotalTeacherEarned, maxTotalTeacherEarned,
                minNewCoursesCreated, maxNewCoursesCreated,
                minNewEnrollments, maxNewEnrollments
        );

        Page<TeacherDailySummary> pageResult = teacherDailyRepo.findAll(spec, pageable);

        return PaginationResponse.<TeacherDailySummary>builder()
                .data(pageResult.getContent())
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
}
