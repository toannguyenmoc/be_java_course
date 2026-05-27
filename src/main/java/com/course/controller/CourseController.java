package com.course.controller;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.payload.PaginationResponse;
import com.course.request.CourseFirstRequest;
import com.course.request.CourseRequest;
import com.course.response.CourseResponse;
import com.course.service.iface.ICourseService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/courses")
@RequiredArgsConstructor
public class CourseController {

	private final ICourseService iCourseService;

	// Lấy danh sách courses có filter + phân trang
	@GetMapping
	public ResponseEntity<PaginationResponse<CourseResponse>> getFilteredCourses(
			@RequestParam(name = "keyword", required = false) String keyword,
			@RequestParam(name = "title", required = false) String title,
			@RequestParam(name = "slug", required = false) String slug,
			@RequestParam(name = "minPrice", required = false) Double minPrice,
			@RequestParam(name = "maxPrice", required = false) Double maxPrice,
			@RequestParam(name = "accountIds", required = false) List<Integer> accountIds,
			@RequestParam(name = "categoryIds", required = false) List<Integer> categoryIds,
			@RequestParam(name = "createdAt", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdAt,
			@RequestParam(name = "updatedAt", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedAt,
			@RequestParam(name = "active", required = false) Boolean active,
			@RequestParam(name = "approvalStatus", required = false) List<Integer> approvalStatus, Pageable pageable) {
		return ResponseEntity.ok(iCourseService.findAll(pageable, keyword, title, slug, minPrice, maxPrice, accountIds,
				categoryIds, createdAt, updatedAt, active, approvalStatus));
	}

	// Lấy chi tiết 1 course
	@GetMapping("/{id}")
	public ResponseEntity<CourseResponse> getCourseById(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(iCourseService.findById(id));
	}

	// Tạo mới course (giảng viên)
	@PostMapping
	public ResponseEntity<CourseResponse> createCourse(@Valid @RequestBody CourseRequest request) {
		return ResponseEntity.ok(iCourseService.create(request));
	}

	// Cập nhật course (giảng viên)
	@PreAuthorize("@ownershipSecurity.isOwner('course', #id, authentication.principal.accountId)")
	@PutMapping("/{id}")
	public ResponseEntity<CourseResponse> updateCourse(@PathVariable("id") Integer id,
			@Valid @RequestBody CourseRequest request) {
		return ResponseEntity.ok(iCourseService.update(id, request));
	}

	// Xóa course (giảng viên)
	@PreAuthorize("@ownershipSecurity.isOwner('course', #id, authentication.principal.accountId)")
	@DeleteMapping("/{id}")
	public ResponseEntity<CourseResponse> deleteCourse(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(iCourseService.delete(id));
	}

	@PostMapping("/first")
	public ResponseEntity<CourseResponse> createFirstCourse(@Valid @RequestBody CourseFirstRequest request) {
		return ResponseEntity.ok(iCourseService.createFirstCourse(request));
	}

	@PutMapping("/approval/{courseId}")
	public ResponseEntity<CourseResponse> approveCourse(@PathVariable Integer courseId,
			@RequestParam("approvalStatus") Integer approvalStatus) {
		return ResponseEntity.ok(iCourseService.approvalClient(courseId, approvalStatus));
	}

    @GetMapping("/check-chapter")
    public ResponseEntity<?> checkChapterExists(@RequestParam("courseId") Integer courseId) {


        return ResponseEntity.ok(iCourseService.checkChapter(courseId));
    }

	@PostMapping("/{courseId}/clone")
	public ResponseEntity<CourseResponse> cloneCourse(@PathVariable Integer courseId) {
		return ResponseEntity.ok(iCourseService.cloneCourse(courseId));
	}

}
