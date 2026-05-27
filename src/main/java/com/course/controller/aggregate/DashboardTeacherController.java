package com.course.controller.aggregate;

import com.course.response.aggregate.DashboardTeacherStatResponse;
import com.course.service.impl.aggregate.DashboardTeacherService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Year;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/teacher/dashboard")
@RequiredArgsConstructor
public class DashboardTeacherController {

    private final DashboardTeacherService dashboardTeacherService;

    // Tổng quan khi load trang Teacher Dashboard
    @GetMapping
    public ResponseEntity<DashboardTeacherStatResponse> getDashboard(
            @RequestParam(required = false) Integer year,
            @RequestParam int teacherId,
            @RequestParam(defaultValue = "5") int topN,
            @RequestParam(required = false) Integer courseId,
            @RequestParam(required = false) Integer categoryId
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        DashboardTeacherStatResponse stats = dashboardTeacherService.getDashboardStats(
                selectedYear, teacherId, topN, courseId, categoryId
        );
        return ResponseEntity.ok(stats);
    }

    // 1. Doanh thu theo tháng
    @GetMapping("/revenue")
    public ResponseEntity<List<Map<String, Object>>> getRevenueByMonth(
            @RequestParam(required = false) Integer year,
            @RequestParam int teacherId
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        return ResponseEntity.ok(dashboardTeacherService.getRevenueByMonth(selectedYear, teacherId));
    }

    // 2. Ghi danh theo tháng
    @GetMapping("/enrollment")
    public ResponseEntity<List<Map<String, Object>>> getEnrollmentByMonth(
            @RequestParam(required = false) Integer year,
            @RequestParam int teacherId
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        return ResponseEntity.ok(dashboardTeacherService.getEnrollmentByMonth(selectedYear, teacherId));
    }

    // 3. Top khóa học
    @GetMapping("/top-courses")
    public ResponseEntity<List<Map<String, Object>>> getTopCourses(
            @RequestParam(defaultValue = "5") int topN,
            @RequestParam int teacherId
    ) {
        return ResponseEntity.ok(dashboardTeacherService.getTopCourses(topN, teacherId));
    }

    // 4. Tăng trưởng theo khóa học
    @GetMapping("/course-growth")
    public ResponseEntity<List<Map<String, Object>>> getCourseGrowthTrend(
            @RequestParam(required = false) Integer year,
            @RequestParam int teacherId,
            @RequestParam int courseId
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        return ResponseEntity.ok(dashboardTeacherService.getCourseGrowthTrend(selectedYear, teacherId, courseId));
    }

    // 5. Tăng trưởng theo Category
    @GetMapping("/category-growth")
    public ResponseEntity<List<Map<String, Object>>> getCategoryGrowthByMonth(
            @RequestParam(required = false) Integer year,
            @RequestParam int categoryId,
            @RequestParam int teacherId
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        return ResponseEntity.ok(dashboardTeacherService.getCategoryGrowthByMonth(selectedYear, categoryId, teacherId));
    }
}
