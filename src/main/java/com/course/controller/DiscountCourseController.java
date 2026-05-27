package com.course.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.payload.PaginationResponse;
import com.course.request.DiscountCourseRequest;
import com.course.response.DiscountCourseResponse;
import com.course.service.impl.DiscountCourseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/discount-courses")
public class DiscountCourseController {

    @Autowired
    private DiscountCourseService discountCourseService;

    // Lấy danh sách DiscountCourse có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<DiscountCourseResponse>> getFilteredDiscountCourses(
            @RequestParam(name = "discountId", required = false) Integer discountId,
            @RequestParam(name = "courseId", required = false) Integer courseId,
            @RequestParam(name = "quantity", required = false) Integer quantity,
            @RequestParam(name = "createdFrom", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            @RequestParam(name = "active", required = false) Boolean active,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(discountCourseService.findAll(
                pageable, discountId, courseId, quantity, createdFrom, createdTo, active, accountId
        ));
    }

    // Lấy chi tiết 1 DiscountCourse
    @GetMapping("/{id}")
    public ResponseEntity<DiscountCourseResponse> getDiscountCourseById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(discountCourseService.findById(id));
    }

    // Tạo mới nhiều DiscountCourse (gán mã cho nhiều khóa học)
    @PostMapping
    public ResponseEntity<List<DiscountCourseResponse>> createDiscountCourses(
            @Valid @RequestBody List<DiscountCourseRequest> requests
    ) {
        return ResponseEntity.ok(discountCourseService.createMany(requests));
    }

    // Cập nhật số lượng cho 1 DiscountCourse
    @PutMapping("/{id}")
    public ResponseEntity<DiscountCourseResponse> updateDiscountCourse(
            @PathVariable("id") Integer id,
            @Valid @RequestBody DiscountCourseRequest request
    ) {
        return ResponseEntity.ok(discountCourseService.update(id, request));
    }

    // Xóa DiscountCourse
    @DeleteMapping("/{id}")
    public ResponseEntity<DiscountCourseResponse> deleteDiscountCourse(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(discountCourseService.delete(id));
    }
}
