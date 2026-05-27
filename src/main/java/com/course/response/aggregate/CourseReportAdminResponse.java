package com.course.response.aggregate;

import java.util.Date;

import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import lombok.Data;
import net.jcip.annotations.Immutable;

@Entity
@Immutable
@Subselect("SELECT * FROM vw_AdminCourseReports")
@Synchronize({"report_courses", "course_registrations", "courses", "accounts", "report_reasons"})
@Data
public class CourseReportAdminResponse {
	
	@Id
	private Integer courseId;
    private String courseTitle;

    private Integer instructorId;
    private String instructorName;

    private Long totalReports;
    private Long unreadReports;

    private String mainReason; // lý do chính
    private Date lastReportAt;
}
