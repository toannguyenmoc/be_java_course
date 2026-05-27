package com.course.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.request.ReviewRequest;
import com.course.response.ReviewResponse;
import com.course.payload.PaginationResponse;
import com.course.service.iface.IReviewService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/reviews")
public class ReviewController {

    @Autowired
    private IReviewService iReviewService;

    // Lấy danh sách reviews có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<ReviewResponse>> getFilteredReviews(
            @RequestParam(name = "keyword", required = false) String keyword,
            @RequestParam(name = "rating", required = false) Integer rating,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            @RequestParam(name = "courseId", required = false) Integer courseId,
            @RequestParam(name = "fromDate", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date fromDate,
            @RequestParam(name = "toDate", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date toDate,
            @RequestParam(name = "hasParent", required = false) Boolean hasParent,
            @RequestParam(name = "courseRegistrationId", required = false) Integer courseRegistrationId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(iReviewService.findAll(
                pageable, keyword, rating, accountId, courseId, fromDate, toDate, hasParent, courseRegistrationId
        ));
    }

    // Lấy chi tiết 1 review
    @GetMapping("/{id}")
    public ResponseEntity<ReviewResponse> getReviewById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iReviewService.findById(id));
    }

    // Tạo mới review
    @PostMapping
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody ReviewRequest request) {
        return ResponseEntity.ok(iReviewService.create(request));
    }

    // Cập nhật review
    @PutMapping("/{id}")
    public ResponseEntity<ReviewResponse> updateReview(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ReviewRequest request
    ) {
        return ResponseEntity.ok(iReviewService.update(id, request));
    }

    // Xóa review
    @DeleteMapping("/{id}")
    public ResponseEntity<ReviewResponse> deleteReview(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iReviewService.delete(id));
    }
}
