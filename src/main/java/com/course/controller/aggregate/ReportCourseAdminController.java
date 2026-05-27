package com.course.controller.aggregate;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.payload.PaginationResponse;
import com.course.response.ReportCourseResponse;
import com.course.response.aggregate.CourseReportAdminResponse;
import com.course.service.iface.IReportCourseService;
import com.course.service.impl.aggregate.CourseReportAdminService;

@RestController
@RequestMapping("/api/admin/report-courses")
public class ReportCourseAdminController {

    @Autowired
    private CourseReportAdminService courseReportAdminService;
    
    @Autowired
    private IReportCourseService reportCourseService;

    /**
     * Danh sách các khóa học bị report 
     */
    @GetMapping
    public ResponseEntity<PaginationResponse<CourseReportAdminResponse>> getCourseReports(
            @RequestParam(name = "instructorId", required = false) Integer instructorId,
            @RequestParam(name = "instructorName", required = false) String instructorName,
            @RequestParam(name = "courseTitle", required = false) String courseTitle,
            @RequestParam(name = "mainReason", required = false) String mainReason,

            @RequestParam(name = "reportedFrom", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date reportedFrom,

            @RequestParam(name = "reportedTo", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date reportedTo,

            @RequestParam(name = "minTotalReports", required = false) Long minTotalReports,
            @RequestParam(name = "minUnreadReports", required = false) Long minUnreadReports,

            Pageable pageable
    ) {
        return ResponseEntity.ok(
        		courseReportAdminService.findCourseReportAdmin(
                        pageable,
                        instructorId,
                        instructorName,
                        courseTitle,
                        mainReason,
                        reportedFrom,
                        reportedTo,
                        minTotalReports,
                        minUnreadReports
                )
        );
    }
    
    @PatchMapping("/{id}/toggle-status")
    public ResponseEntity<ReportCourseResponse> toggleStatus(@PathVariable Integer id) {
        return ResponseEntity.ok(reportCourseService.toggleStatus(id));
    }


}
