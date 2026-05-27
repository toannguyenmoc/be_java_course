package com.course.response.aggregate;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class DashboardTeacherStatResponse {

    //  Doanh thu theo tháng (Line Chart)
    private List<Map<String, Object>> revenueByMonth;

    //  Số lượng học viên theo tháng (Line Chart)
    private List<Map<String, Object>> enrollmentByMonth;

    //  Top khóa học nhiều học viên nhất (Bar Chart)
    private List<Map<String, Object>> topCourses;

    //  Khóa học tăng trưởng cao nhất (Growth Chart)
    private List<Map<String, Object>> courseGrowthTrend;

    //  Tăng trưởng theo Category của giảng viên (Growth Chart)
    private List<Map<String, Object>> categoryGrowthByMonth;
}
