package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.ReviewMapper;
import com.course.model.Review;
import com.course.payload.PaginationResponse;
import com.course.repository.ReviewRepository;
import com.course.request.ReviewRequest;
import com.course.response.ReviewResponse;
import com.course.service.filter.FReviewService;
import com.course.service.iface.IReviewService;
import com.course.util.S3Util;

@Service
public class ReviewService implements IReviewService {

    @Autowired
    private ReviewRepository reviewRepository;

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private S3Util s3Util;

    @Override
    public ReviewResponse create(ReviewRequest request) {
        Review review = reviewMapper.toEntity(request);

        // nếu có parentId thì gắn parent
        if (request.getParentId() != null) {
            Review parent = reviewRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent review not found"));
            review.setParent(parent);
        }

        return reviewMapper.toResponse(reviewRepository.save(review), s3Util);
    }

    @Override
    public ReviewResponse update(Integer id, ReviewRequest request) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));

        // cập nhật content, rating
        review.setContent(request.getContent());
        review.setRating(request.getRating());

        // cập nhật parent (nếu null thì xóa parent)
        if (request.getParentId() != null) {
            Review parent = reviewRepository.findById(request.getParentId())
                    .orElseThrow(() -> new ResourceNotFoundException("Parent review not found"));
            review.setParent(parent);
        } else {
            review.setParent(null);
        }

        return reviewMapper.toResponse(reviewRepository.save(review), s3Util);
    }

    @Override
    public ReviewResponse delete(Integer id) {
        ReviewResponse dto = findById(id);
        reviewRepository.deleteById(id);
        return dto;
    }

    @Override
    public PaginationResponse<ReviewResponse> findAll(
            Pageable pageable,
            String keyword,
            Integer rating,
            Integer accountId,
            Integer courseId,
            Date fromDate,
            Date toDate,
            Boolean hasParent,
            Integer courseRegistrationId
    ) {
        Specification<Review> spec = FReviewService.filterSpec(
                keyword,
                rating,
                accountId,
                courseId,
                fromDate,
                toDate,
                hasParent,
                courseRegistrationId
        );

        Page<Review> pageResult = reviewRepository.findAll(spec, pageable);
        List<ReviewResponse> dtos = reviewMapper.toResponseList(pageResult.getContent(), s3Util);

        return PaginationResponse.<ReviewResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public ReviewResponse findById(Integer id) {
        Review review = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review not found"));
        return reviewMapper.toResponse(review, s3Util);
    }
    
//    @Override
//    public List<ReviewResponse> findByCourseId(Integer courseId) {
//        List<Review> reviews = reviewRepository.findByCourseIdWithChildren(courseId);
//        return reviewMapper.toResponseList(reviews);
//    }
}
