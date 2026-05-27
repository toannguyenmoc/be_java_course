package com.course.service.iface;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.DiscountDefaultRequest;
import com.course.request.DiscountRequest;
import com.course.response.DiscountResponse;

@Service
public interface IDiscountService {

	DiscountResponse create(DiscountRequest request);

	DiscountResponse delete(Integer id);

	PaginationResponse<DiscountResponse> findAll(Pageable pageable, String title,String discountCode, String description,
			Double discountPercent, Date startDate, Date endDate, Date createdAt, Date updatedAt, 
			Boolean active, Integer accountId
	);

	DiscountResponse findById(Integer id);

	DiscountResponse update(Integer id, DiscountRequest request);

	List<DiscountResponse> createMultipleDiscounts(List<DiscountRequest> requests);
	
	DiscountResponse createDefaultDiscount(DiscountDefaultRequest request);
	DiscountResponse updateDefaultDiscount(DiscountDefaultRequest request, Integer id);
	
	
}
