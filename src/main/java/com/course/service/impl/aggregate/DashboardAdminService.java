package com.course.service.impl.aggregate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.course.response.aggregate.DashboardAdminStatResponse;

import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DashboardAdminService {

    @Autowired
    private JdbcTemplate jdbc;

    // tổng khi load trang
    public DashboardAdminStatResponse getDashboardStats(int topN, int year) {
        DashboardAdminStatResponse dto = new DashboardAdminStatResponse();

        dto.setUserByRole(getUserByRole());
        dto.setAdminRevenue(getAdminRevenue(year));
        dto.setCourseStatus(getCourseStatus());
        dto.setEnrollmentByMonth(getEnrollmentByMonth(year));
        dto.setTopTeachers(getTopTeachers(topN));
        dto.setTopCourses(getTopCourses(topN));

        return dto;
    }

    // Người dùng theo vai trò
    public List<Map<String, Object>> getUserByRole() {
        return jdbc.queryForList("EXEC sp_UserStatisticsByRole");
    }

    // Doanh thu theo năm
    public List<Map<String, Object>> getAdminRevenue(int year) {
        return jdbc.queryForList("EXEC sp_AdminRevenueByMonth ?", year);
    }

    // Trạng thái khóa học
    public List<Map<String, Object>> getCourseStatus() {
        return jdbc.queryForList("EXEC sp_CourseStatusStatistics");
    }

    // Ghi danh theo tháng
    public List<Map<String, Object>> getEnrollmentByMonth(int year) {
        return jdbc.queryForList("EXEC sp_EnrollmentByMonth ?", year);
    }

    // Top giảng viên
    public List<Map<String, Object>> getTopTeachers(int topN) {
        return jdbc.queryForList("EXEC sp_TopTeachers ?", topN);
    }

    // Top khóa học
    public List<Map<String, Object>> getTopCourses(int topN) {
        return jdbc.queryForList("EXEC sp_TopCourses ?", topN);
    }
}
