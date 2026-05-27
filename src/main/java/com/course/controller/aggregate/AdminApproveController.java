package com.course.controller.aggregate;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.ApproveCourseRequest;
import com.course.request.BlockCourseRequest;
import com.course.response.CourseResponse;
import com.course.service.iface.ICourseService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/course")
public class AdminApproveController {
	
	private final ICourseService courseService;
	
	/**
     * Admin duyệt hoặc từ chối khóa học
     */
    @PutMapping("approval/{id}")
    public ResponseEntity<CourseResponse> approveCourse(
            @PathVariable("id") Integer courseId,
            @Valid @RequestBody ApproveCourseRequest request) {

        CourseResponse response = courseService.approvalAdmin(courseId, request);
        return ResponseEntity.ok(response);
    }
    
	@PutMapping("block/{id}")
	public void blockCourse(@PathVariable Integer id, @RequestBody BlockCourseRequest request) {
		courseService.blockCourse(id, request);
	}
}
