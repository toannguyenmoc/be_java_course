package com.course.controller;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.model.Account;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountRepository;
import com.course.request.CommissionRequest;
import com.course.response.CommissionResponse;
import com.course.service.EmailService;
import com.course.service.impl.CommissionService;
import com.course.service.impl.aggregate.SendMail;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/commissions")
public class CommissionController {

	@Autowired
	private CommissionService commissionService;

	@Autowired
	private AccountRepository accountRepository; // để lấy danh sách giảng viên

	private SendMail sendMail;

	@Autowired
	public CommissionController(CommissionService commissionService, AccountRepository accountRepository,
			SendMail sendMail) {
		this.commissionService = commissionService;
		this.accountRepository = accountRepository;
		this.sendMail = sendMail;
	}

	// Lấy danh sách courses có filter + phân trang
	@GetMapping
	public ResponseEntity<PaginationResponse<CommissionResponse>> getFilteredCommissions(
			@RequestParam(name = "keyword", required = false) String keyword,
			@RequestParam(name = "commissionPercent", required = false) Double commissionPercent,

			@RequestParam(name = "accountId", required = false) Integer accountId,
			@RequestParam(name = "createdAt", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdAt,
			@RequestParam(name = "applicableDate", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date applicableDate,
			Pageable pageable) {
		return ResponseEntity.ok(
				commissionService.findAll(pageable, keyword, commissionPercent, accountId, createdAt, applicableDate));
	}

	// Lấy chi tiết 1 course
	@GetMapping("/{id}")
	public ResponseEntity<CommissionResponse> getCommissionById(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(commissionService.findById(id));
	}

	// Tạo mới course (giảng viên)
	@PostMapping
	public CommissionResponse createCommission(@RequestBody CommissionRequest request) {
		Date now = new Date();
		if (request.getApplicableDate().before(now)) {
			throw new IllegalArgumentException("Ngày áp dụng phải là tương lai");
		}

		// 1️⃣ Tạo commission
		CommissionResponse response = commissionService.create(request);

		// 2️⃣ Lấy danh sách giáo viên
		List<Account> teachers = accountRepository.findByRole_RoleNameIgnoreCase("teacher");

		// 3️⃣ Gửi email async
		for (Account teacher : teachers) {
			if (teacher.getEmail() != null && !teacher.getEmail().isEmpty()) {
				sendMail.sendNewCommissionNotification(teacher.getEmail(), request.getCommissionPercent(),
						request.getApplicableDate());
			}
		}

		return response;
	}

	// Cập nhật course (giảng viên)
	@PutMapping("/{id}")
	public ResponseEntity<CommissionResponse> updateCommission(@PathVariable("id") Integer id,
			@Valid @RequestBody CommissionRequest request) {
		return ResponseEntity.ok(commissionService.update(id, request));
	}

	// Xóa course (giảng viên)
	@DeleteMapping("/{id}")
	public ResponseEntity<CommissionResponse> deleteCommission(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(commissionService.delete(id));
	}
}
