package com.course.controller;

import com.course.payload.PaginationResponse;
import com.course.request.DiscountDefaultRequest;
import com.course.request.DiscountRequest;
import com.course.response.DiscountResponse;
import com.course.service.iface.IDiscountService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.Date;
import java.util.List;

@RestController
@RequestMapping("/api/discounts")
@RequiredArgsConstructor
@Validated
public class DiscountController {

	private final IDiscountService iDiscountService;

	// Lấy danh sách discount có filter + phân trang
	@GetMapping
	public ResponseEntity<PaginationResponse<DiscountResponse>> getFilteredDiscounts(
			@RequestParam(name = "title", required = false) String title,
			@RequestParam(name = "discountCode", required = false) String discountCode,
			@RequestParam(name = "description", required = false) String description,
			@RequestParam(name = "discountPercent", required = false) Double discountPercent,
			@RequestParam(name = "startDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date startDate,
			@RequestParam(name = "endDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date endDate,
			@RequestParam(name = "createdAt", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdAt,
			@RequestParam(name = "updatedAt", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedAt,
			@RequestParam(name = "active", required = false) Boolean active,
			@RequestParam(name = "accountId", required = false) Integer accountId,
			Pageable pageable) {
		return ResponseEntity.ok(iDiscountService.findAll(pageable, title, discountCode, description, discountPercent,
				startDate, endDate, createdAt, updatedAt, active, accountId));
	}

	// Lấy chi tiết discount theo ID
	@GetMapping("/{id}")
	public ResponseEntity<DiscountResponse> getDiscountById(@PathVariable Integer id) {
		return ResponseEntity.ok(iDiscountService.findById(id));
	}

	// Cập nhật discount
	@PutMapping("/{id}")
	public ResponseEntity<DiscountResponse> updateDiscount(@PathVariable Integer id,
			@Valid @RequestBody DiscountDefaultRequest request) {
		return ResponseEntity.ok(iDiscountService.updateDefaultDiscount(request, id));
	}

	// Xóa discount
	@DeleteMapping("/{id}")
	public ResponseEntity<DiscountResponse> deleteDiscount(@PathVariable Integer id) {
		return ResponseEntity.ok(iDiscountService.delete(id));
	}

	// Tạo nhiều discount cùng lúc
	@PostMapping("/bulk")
	public ResponseEntity<List<DiscountResponse>> createBulkDiscounts(
			@RequestBody @NotEmpty(message = "Discount list cannot be empty") List<@Valid DiscountRequest> requests) {
		List<DiscountResponse> responses = iDiscountService.createMultipleDiscounts(requests);
		return ResponseEntity.ok(responses);
	}

	@PostMapping()
	public ResponseEntity<DiscountResponse> createDefaultDiscount(
			@Validated @RequestBody DiscountDefaultRequest request) {
		DiscountResponse response = iDiscountService.createDefaultDiscount(request);
		return ResponseEntity.ok(response);
	}
}
