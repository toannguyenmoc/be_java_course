package com.course.response.aggregate;

import java.util.List;
import java.util.Map;

import lombok.Data;

@Data
public class DashboardAdminStatResponse {
	
	private List<Map<String, Object>> userByRole;
    private List<Map<String, Object>> adminRevenue;
    private List<Map<String, Object>> courseStatus;
    private List<Map<String, Object>> enrollmentByMonth;
    private List<Map<String, Object>> topTeachers;
    private List<Map<String, Object>> topCourses;
}
