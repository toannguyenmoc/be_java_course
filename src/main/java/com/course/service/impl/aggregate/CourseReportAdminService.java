package com.course.service.impl.aggregate;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.repository.aggregate.CourseReportAdminRepository;
import com.course.response.aggregate.CourseReportAdminResponse;
import com.course.service.filter.aggregate.CourseReportAdminFilterService;

@Service
public class CourseReportAdminService {

	@Autowired
	private CourseReportAdminRepository courseReportAdminRepo;
	
	public PaginationResponse<CourseReportAdminResponse> findCourseReportAdmin(
	        Pageable pageable,
	        Integer instructorId,
	        String instructorName,
	        String courseTitle,
	        String mainReason,
	        Date reportedFrom,
	        Date reportedTo,
	        Long minTotalReports,
	        Long minUnreadReports
	) {
	    Specification<CourseReportAdminResponse> spec =
	            CourseReportAdminFilterService.filterSpec(
	                    instructorId,
	                    instructorName,
	                    courseTitle,
	                    mainReason,
	                    reportedFrom,
	                    reportedTo,
	                    minTotalReports,
	                    minUnreadReports
	            );

	    Page<CourseReportAdminResponse> pageResult = courseReportAdminRepo.findAll(spec, pageable);

	    return PaginationResponse.<CourseReportAdminResponse>builder()
	            .data(pageResult.getContent())
	            .currentPage(pageResult.getNumber())
	            .totalItems(pageResult.getTotalElements())
	            .totalPages(pageResult.getTotalPages())
	            .build();
	}

}
