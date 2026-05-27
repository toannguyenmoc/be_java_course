package com.course.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.payload.PaginationResponse;
import com.course.request.CourseRegistrationForCourseFreeRequest;
import com.course.response.CourseRegistrationResponse;
import com.course.service.iface.ICourseRegistrationService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/course-registrations")
public class CourseRegistrationController {

    @Autowired
    private ICourseRegistrationService iCourseRegistrationService;
    
    @GetMapping
	public ResponseEntity<PaginationResponse<CourseRegistrationResponse>> getFilteredCourseRegistrations(
            @RequestParam(name = "fromDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fromDate,
            @RequestParam(name = "toDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date toDate,
            @RequestParam(name = "accountIdMyCourse", required = false) Integer accountId,
            //trang thai cua registration
            @RequestParam(name = "status", required = false) Integer status,

            //loc theo course
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "title", required = false) String title,
            @RequestParam(name = "slug", required = false) String slug,
            @RequestParam(name = "minPrice", required = false) Double minPrice,
            @RequestParam(name = "maxPrice", required = false) Double maxPrice,
            @RequestParam(name = "accountIds", required = false) List<Integer> accountIds,
            @RequestParam(name = "categoryIds", required = false) List<Integer> categoryIds,
            @RequestParam(name = "createdAt", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdAt,
            @RequestParam(name = "updatedAt", required = false) 
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedAt,

            Pageable pageable) {
		return ResponseEntity.ok(iCourseRegistrationService.findAll(fromDate, toDate, accountId, status, 
            keyword, title, slug, minPrice, maxPrice, accountIds, categoryIds, createdAt, updatedAt, pageable));
	}

    @GetMapping("/{id}")
    public ResponseEntity<CourseRegistrationResponse> getCourseRegistrationById(@PathVariable Integer id) {
        return ResponseEntity.ok(iCourseRegistrationService.findById(id));
    }

    @PostMapping("/free")
    public ResponseEntity<CourseRegistrationResponse> createForCourseFree(
        @RequestBody @Valid CourseRegistrationForCourseFreeRequest courseFreeRequest
    ){

        CourseRegistrationResponse courseRegistrationResponse = iCourseRegistrationService.createForCourseFree(courseFreeRequest);
        return ResponseEntity.ok(courseRegistrationResponse);
    }

}
