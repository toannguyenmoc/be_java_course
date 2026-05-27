package com.course.service.impl;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Date;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.BadRequestException;
import com.course.exception.ResourceNotFoundException;
import com.course.mapper.DiscountCourseMapper;
import com.course.mapper.DiscountMapper;
import com.course.model.Account;
import com.course.model.Course;
import com.course.model.Discount;
import com.course.model.DiscountCourse;
import com.course.payload.PaginationResponse;
import com.course.repository.CourseRepository;
import com.course.repository.DiscountRepository;
import com.course.request.DiscountCourseRequest;
import com.course.request.DiscountDefaultRequest;
import com.course.request.DiscountRequest;
import com.course.response.DiscountResponse;
import com.course.service.filter.FDiscountService;
import com.course.service.iface.IDiscountService;
import com.course.validation.DiscountValidator;

import jakarta.transaction.Transactional;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class DiscountService implements IDiscountService {

	private final DiscountRepository discountRepository;
	private final CourseRepository courseRepository;
	private final DiscountMapper discountMapper;
	private final DiscountCourseMapper discountCourseMapper;
	private final DiscountValidator discountValidator;

	@Transactional
	@Override
	public List<DiscountResponse> createMultipleDiscounts(List<@Valid DiscountRequest> requests) {
	    discountValidator.validateBulk(requests);

	    List<Discount> savedDiscounts = new ArrayList<>();

	    for (DiscountRequest request : requests) {
	        // Kiểm tra trùng courseId trong cùng discount
	        Set<Integer> courseIdSet = new HashSet<>();
	        for (DiscountCourseRequest courseRequest : request.getDiscountCourses()) {
	            if (!courseIdSet.add(courseRequest.getCourseId())) {
	                throw new IllegalArgumentException(
	                        "Trùng courseId trong cùng discount: " + courseRequest.getCourseId());
	            }
	        }
	        
	        // Kiểm tra logic giảm giá trước khi lưu
	        List<Integer> courseIds = request.getDiscountCourses().stream()
	            .map(DiscountCourseRequest::getCourseId)
	            .toList();

	        Double minPrice = courseRepository.findMinPriceByCourseIds(courseIds);
	        if (minPrice != null && request.getDiscountPercent() >= minPrice) {
	            throw new BadRequestException(
	                "Giá giảm " + request.getDiscountPercent() + " phải nhỏ hơn giá gốc thấp nhất " + minPrice +
	                " trong discount có các khóa học: " + courseIds);
	        }

	        // Ánh xạ DiscountRequest → Discount entity
	        Discount discount = discountMapper.toEntity(request);
	        discount.setActive(request.getActive());

	        // Ánh xạ danh sách DiscountCourseRequest → DiscountCourse entity
	        List<DiscountCourse> discountCourses = request.getDiscountCourses().stream().map(courseRequest -> {
	            DiscountCourse course = discountCourseMapper.toEntity(courseRequest);
	            course.setDiscount(discount); // gán liên kết
	            course.setActive(true);
	            course.setUsedCount(0);
	            return course;
	        }).toList();

	        // Gắn danh sách vào discount
	        discount.setDiscountCourses(discountCourses);

	        // Lưu vào DB
	        Discount saved = discountRepository.save(discount);
	        savedDiscounts.add(saved);
	    }

	    // Trả về danh sách response DTO
	    return discountMapper.toResponseList(savedDiscounts);
	}


	@Override
	public DiscountResponse create(DiscountRequest request) {
		Discount discount = discountMapper.toEntity(request);
		return discountMapper.toResponse(discountRepository.save(discount));
	}

	@Override
	public DiscountResponse delete(Integer id) {
		DiscountResponse dto = findById(id);
		discountRepository.deleteById(id);
		return dto;
	}

	@Override
	public PaginationResponse<DiscountResponse> findAll(Pageable pageable,

			String title, String discountCode, String description, Double discountPercent, Date startDate, Date endDate, Date createdAt,
			Date updatedAt, Boolean active, Integer accountId) {
		Specification<Discount> spec = FDiscountService.filterSpec(title, discountCode, description, discountPercent, startDate,
				endDate, createdAt, updatedAt, active, accountId);

		Page<Discount> pageResult = discountRepository.findAll(spec, pageable);
		List<DiscountResponse> dtos = discountMapper.toResponseList(pageResult.getContent());

		return PaginationResponse.<DiscountResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
	}

	@Override
	public DiscountResponse findById(Integer id) {
		Discount discount = discountRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Course not found"));
		return discountMapper.toResponse(discount);
	}

	@Override
	@Transactional
	public DiscountResponse update(Integer id, @Valid DiscountRequest request) {
	    // Tìm discount hiện tại
	    Discount existing = discountRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy discount có id = " + id));

	    // Kiểm tra đã có lượt sử dụng chưa (nếu có, cấm sửa)
	    boolean hasUsed = existing.getDiscountCourses().stream()
	            .anyMatch(dc -> dc.getUsedCount() != null && dc.getUsedCount() > 0);
	    if (hasUsed) {
	        throw new IllegalStateException("Không thể chỉnh sửa vì mã giảm giá đã được sử dụng.");
	    }

	    // Cập nhật thông tin cơ bản (không đụng tới ID, usedCount)
	    existing.setTitle(request.getTitle());
	    existing.setDescription(request.getDescription());
	    existing.setDiscountPercent(request.getDiscountPercent());
	    existing.setActive(request.getActive());

	    // Đồng bộ danh sách DiscountCourses
	    //    - Thêm mới nếu course chưa tồn tại
	    //    - Cập nhật quantity nếu course đã có
	    //    - Xóa mềm (isActive = false) nếu course bị remove khỏi request
	    List<Integer> incomingCourseIds = request.getDiscountCourses().stream()
	            .map(DiscountCourseRequest::getCourseId)
	            .toList();

	    // Vô hiệu hóa các khóa học không còn trong request
	    existing.getDiscountCourses().forEach(dc -> {
	        if (!incomingCourseIds.contains(dc.getCourse().getId())) {
	            dc.setActive(false);
	            dc.setUpdatedAt(new Date());
	        }
	    });

	    // Cập nhật hoặc thêm mới khóa học trong request
	    for (DiscountCourseRequest courseReq : request.getDiscountCourses()) {
	        DiscountCourse existingCourse = existing.getDiscountCourses().stream()
	                .filter(dc -> dc.getCourse().getId().equals(courseReq.getCourseId()))
	                .findFirst()
	                .orElse(null);

	        if (existingCourse != null) {
	            // cập nhật quantity
	            existingCourse.setQuantity(courseReq.getQuantity());
	            existingCourse.setActive(true);
	            existingCourse.setUpdatedAt(new Date());
	        } else {
	            // thêm mới
	            DiscountCourse newCourse = discountCourseMapper.toEntity(courseReq);
	            newCourse.setDiscount(existing);
	            newCourse.setUsedCount(0);
	            newCourse.setActive(true);
	            existing.getDiscountCourses().add(newCourse);
	        }
	    }

	    // Lưu thay đổi
	    Discount updated = discountRepository.save(existing);
	    return discountMapper.toResponse(updated);
	}
	
	@Transactional
    @Override
    public DiscountResponse createDefaultDiscount(DiscountDefaultRequest request) {
		
		Account account = new Account();
		account.setId(request.getAccountId());
		
        // Tạo Discount entity
        Discount discount = new Discount();
        discount.setAccount(account);
        discount.setDiscountPercent(request.getDiscountPercent());
        discount.setActive(request.getActive() != null ? request.getActive() : true);
        discount.setDefaultDiscount(true); // luôn là mặc định

        Course course = new Course();
        course.setId(request.getCourseId());
        
        // Tạo DiscountCourse entity
        DiscountCourse discountCourse = new DiscountCourse();
        discountCourse.setCourse(course);
        discountCourse.setDiscount(discount);
        discountCourse.setStartDate(request.getStartDate());
        discountCourse.setEndDate(request.getEndDate());
        discountCourse.setActive(true);
        discountCourse.setUsedCount(0);

        // Gắn vào danh sách
        discount.setDiscountCourses(Collections.singletonList(discountCourse));

        // Lưu vào DB
        Discount saved = discountRepository.save(discount);

        // Trả về DTO
        return discountMapper.toResponse(saved);
    }
	
	@Transactional
	@Override
	public DiscountResponse updateDefaultDiscount(DiscountDefaultRequest request, Integer id) {
	    // Tìm discount theo ID
	    Discount discount = discountRepository.findById(id)
	        .orElseThrow(() -> new BadRequestException("Không tìm thấy bản ghi giảm giá với ID: " + id));

	    // Cập nhật thông tin giảm giá
	    discount.setDiscountPercent(request.getDiscountPercent());
	    discount.setActive(true);

	    // Tìm DiscountCourse theo courseId
	    DiscountCourse discountCourse = discount.getDiscountCourses().stream()
	        .filter(dc -> dc.getCourse().getId().equals(request.getCourseId()))
	        .findFirst()
	        .orElseThrow(() -> new BadRequestException("Không tìm thấy DiscountCourse cho courseId: " + request.getCourseId()));
	    
	    Double originalPrice = discountCourse.getCourse().getPrice();
	    Double discountAmount = request.getDiscountPercent();

	    if (discountAmount >= originalPrice) {
	        throw new BadRequestException(
	            "Giá giảm " + discountAmount + " phải nhỏ hơn giá gốc " + originalPrice + 
	            " của khóa học " + discountCourse.getCourse().getTitle());
	    }
	    
	    // Cập nhật thời gian áp dụng
	    discountCourse.setStartDate(request.getStartDate());
	    discountCourse.setEndDate(request.getEndDate());
	    discountCourse.setActive(true);

	    // Lưu lại
	    Discount saved = discountRepository.save(discount);

	    return discountMapper.toResponse(saved);
	}


}
