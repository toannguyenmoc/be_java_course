package com.course.controller.aggregate;

import com.course.response.aggregate.DashboardAdminStatResponse;
import com.course.service.impl.aggregate.DashboardAdminService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Year;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/dashboard")
@RequiredArgsConstructor
public class DashboardAdminController {

    private final DashboardAdminService dashboardAdminService;

    // Tổng quan khi load trang
    @GetMapping
    public ResponseEntity<DashboardAdminStatResponse> getDashboard(
            @RequestParam(defaultValue = "5") int topN,
            @RequestParam(required = false) Integer year
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        DashboardAdminStatResponse stats = dashboardAdminService.getDashboardStats(topN, selectedYear);
        return ResponseEntity.ok(stats);
    }

    // Người dùng theo vai trò
    @GetMapping("/user-role")
    public ResponseEntity<List<Map<String, Object>>> getUserByRole() {
        return ResponseEntity.ok(dashboardAdminService.getUserByRole());
    }

    // Doanh thu theo năm
    @GetMapping("/revenue")
    public ResponseEntity<List<Map<String, Object>>> getRevenue(
            @RequestParam(required = false) Integer year
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        return ResponseEntity.ok(dashboardAdminService.getAdminRevenue(selectedYear));
    }

    // Trạng thái khóa học
    @GetMapping("/course-status")
    public ResponseEntity<List<Map<String, Object>>> getCourseStatus() {
        return ResponseEntity.ok(dashboardAdminService.getCourseStatus());
    }

    // Ghi danh theo tháng
    @GetMapping("/enrollment")
    public ResponseEntity<List<Map<String, Object>>> getEnrollment(
            @RequestParam(required = false) Integer year
    ) {
        int selectedYear = (year != null) ? year : Year.now().getValue();
        return ResponseEntity.ok(dashboardAdminService.getEnrollmentByMonth(selectedYear));
    }

    // Top giảng viên
    @GetMapping("/top-teachers")
    public ResponseEntity<List<Map<String, Object>>> getTopTeachers(
            @RequestParam(defaultValue = "5") int topN
    ) {
        return ResponseEntity.ok(dashboardAdminService.getTopTeachers(topN));
    }

    // Top khóa học
    @GetMapping("/top-courses")
    public ResponseEntity<List<Map<String, Object>>> getTopCourses(
            @RequestParam(defaultValue = "5") int topN
    ) {
        return ResponseEntity.ok(dashboardAdminService.getTopCourses(topN));
    }
}
