package com.course.service.impl.aggregate;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;

import com.course.response.aggregate.DashboardTeacherStatResponse;

import java.util.List;
import java.util.Map;

import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class DashboardTeacherService {

    @Autowired
    private JdbcTemplate jdbc;

    // Tổng khi load trang Teacher Dashboard
    public DashboardTeacherStatResponse getDashboardStats(int year, int teacherId, int topN, Integer courseId, Integer categoryId) {
        DashboardTeacherStatResponse dto = new DashboardTeacherStatResponse();

        dto.setRevenueByMonth(getRevenueByMonth(year, teacherId));
        dto.setEnrollmentByMonth(getEnrollmentByMonth(year, teacherId));
        dto.setTopCourses(getTopCourses(topN, teacherId));
        
        // Nếu có courseId thì lấy tăng trưởng theo khóa học
        if (courseId != null) {
            dto.setCourseGrowthTrend(getCourseGrowthTrend(year, teacherId, courseId));
        }

        // Nếu có categoryId thì lấy tăng trưởng theo category
        if (categoryId != null) {
            dto.setCategoryGrowthByMonth(getCategoryGrowthByMonth(year, categoryId, teacherId));
        }

        return dto;
    }

    // 1. Doanh thu theo tháng
    public List<Map<String, Object>> getRevenueByMonth(int year, int teacherId) {
        return jdbc.queryForList("EXEC sp_TeacherRevenueByMonth ?, ?", year, teacherId);
    }

    // 2. Ghi danh theo tháng
    public List<Map<String, Object>> getEnrollmentByMonth(int year, int teacherId) {
        return jdbc.queryForList("EXEC sp_EnrollmentByMonthByTeacher ?, ?", year, teacherId);
    }

    // 3. Top khóa học
    public List<Map<String, Object>> getTopCourses(int topN, int teacherId) {
        return jdbc.queryForList("EXEC sp_TopCoursesByTeacher ?, ?", topN, teacherId);
    }

    // 4. Tăng trưởng theo khóa học
    public List<Map<String, Object>> getCourseGrowthTrend(int year, int teacherId, int courseId) {
        return jdbc.queryForList("EXEC sp_CourseGrowthTrend ?, ?, ?", year, teacherId, courseId);
    }

    // 5. Tăng trưởng theo Category
    public List<Map<String, Object>> getCategoryGrowthByMonth(int year, int categoryId, int teacherId) {
        return jdbc.queryForList("EXEC sp_TeacherCategoryGrowthByMonth ?, ?, ?", year, categoryId, teacherId);
    }
}
