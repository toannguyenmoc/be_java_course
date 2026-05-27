package com.course.service.impl;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.DiscountCourseMapper;
import com.course.model.DiscountCourse;
import com.course.payload.PaginationResponse;
import com.course.repository.DiscountCourseRepository;
import com.course.request.DiscountCourseRequest;
import com.course.response.DiscountCourseResponse;
import com.course.service.filter.FDiscountCourseService;
import com.course.service.iface.IDiscountCourseService;

@Service
public class DiscountCourseService implements IDiscountCourseService {

    @Autowired
    private DiscountCourseRepository discountCourseRepository;

    @Autowired
    private DiscountCourseMapper discountCourseMapper;

    @Override
    @Transactional
    public List<DiscountCourseResponse> createMany(List<DiscountCourseRequest> requests) {
        List<DiscountCourse> entities = discountCourseMapper.toEntityList(requests);
        List<DiscountCourse> saved = discountCourseRepository.saveAll(entities);
        return discountCourseMapper.toResponseList(saved);
    }

    @Override
    public DiscountCourseResponse update(Integer id, DiscountCourseRequest request) {
        DiscountCourse existing = discountCourseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DiscountCourse not found"));

        existing.setQuantity(request.getQuantity());
        return discountCourseMapper.toResponse(discountCourseRepository.save(existing));
    }

    @Override
    public DiscountCourseResponse delete(Integer id) {
        DiscountCourseResponse dto = findById(id);
        discountCourseRepository.deleteById(id);
        return dto;
    }

    @Override
    public DiscountCourseResponse findById(Integer id) {
        DiscountCourse entity = discountCourseRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("DiscountCourse not found"));
        return discountCourseMapper.toResponse(entity);
    }

    @Override
    public PaginationResponse<DiscountCourseResponse> findAll(
            Pageable pageable,
            Integer discountId,
            Integer courseId,
            Integer quantity,
            java.util.Date createdFrom,
            java.util.Date createdTo,
            Boolean active,
            Integer accountId
    ) {
        Specification<DiscountCourse> spec = FDiscountCourseService.filterSpec(
                discountId, courseId, quantity, createdFrom, createdTo, active, accountId
        );

        Page<DiscountCourse> pageResult = discountCourseRepository.findAll(spec, pageable);
        List<DiscountCourseResponse> dtos = discountCourseMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<DiscountCourseResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
}
