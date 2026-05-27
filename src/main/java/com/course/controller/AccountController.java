package com.course.controller;

import java.sql.Date;
import java.util.Map;
import java.util.Optional;

import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.payload.PaginationResponse;
import com.course.repository.RoleRepository;
import com.course.request.AccountRequest;
import com.course.response.AccountResponse;
import com.course.response.aggregate.AccountBalanceResponse;
import com.course.service.iface.IAccountService;
import com.course.service.impl.aggregate.TeacherBalanceBeforeService;
import com.course.util.S3Util;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/accounts")
@RequiredArgsConstructor
public class AccountController {
	private final IAccountService accountService;
	private final RoleRepository roleRepository;
	private final S3Util s3Util;
	private final TeacherBalanceBeforeService teacherBalanceBeforeService;

	@GetMapping
	public ResponseEntity<PaginationResponse<AccountResponse>> findAll(
			@PageableDefault(size = 10, sort = "id") Pageable pageable, @RequestParam(required = false) String email,
			@RequestParam(required = false) String fullname, @RequestParam(required = false) String phone,
			@RequestParam(required = false) Boolean gender,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date birthday,
			@RequestParam(required = false) @DateTimeFormat(pattern = "yyyy-MM-dd") Date createdAt,
			@RequestParam(required = false) Boolean active, @RequestParam(required = false) String provider,
			@RequestParam(required = false) Integer roleId) {
		PaginationResponse<AccountResponse> result = accountService.findAll(pageable, email, fullname, phone, gender,
				birthday, createdAt, active, provider, roleId);
		return ResponseEntity.ok(result);
	}

	@GetMapping("/{id}")
	public AccountResponse getById(@PathVariable Integer id) {
		AccountResponse account = accountService.findById(id);
		if(account.getAvatarUrl() != null) {
			account.setAvatarUrl(s3Util.generatePresignedGetUrl(account.getAvatarUrl()).toString());
		}
		return account;
	}

	@GetMapping("/students")
	public ResponseEntity<PaginationResponse<AccountResponse>> getStudents(
			@PageableDefault(size = 10) Pageable pageable, @RequestParam(required = false) String email,
			@RequestParam(required = false) String fullname, @RequestParam(required = false) String phone) {
		Integer studentRoleId = roleRepository.findByRoleName("STUDENT").get().getId();
		PaginationResponse<AccountResponse> result = accountService.findAll(pageable, email, fullname, phone, null,
				null, null, null, null, studentRoleId);
		return ResponseEntity.ok(result);
	}

	@GetMapping("/teachers")
	public ResponseEntity<PaginationResponse<AccountResponse>> getTeachers(
			@PageableDefault(size = 10) Pageable pageable, @RequestParam(required = false) String email,
			@RequestParam(required = false) String fullname, @RequestParam(required = false) String phone) {
		Integer teacherRoleId = roleRepository.findByRoleName("TEACHER").get().getId();
		PaginationResponse<AccountResponse> result = accountService.findAll(pageable, email, fullname, phone, null,
				null, null, null, null, teacherRoleId);
		return ResponseEntity.ok(result);
	}

	@PutMapping("/{id}")
	public AccountResponse update(@PathVariable Integer id, @Valid @RequestBody AccountRequest account) {
		return accountService.update(id, account);
	}

	@PutMapping("/{id}/block")
	public AccountResponse block(@PathVariable Integer id) {
		return accountService.blockAccount(id);
	}

	@DeleteMapping("/students")
	public void deleteStudents() {
		accountService.deleteAllStudents();
	}

	@DeleteMapping("/teachers")
	public void deleteTeachers() {
		accountService.deleteAllTeachers();
	}

	@GetMapping("/balance/{id}")
	public ResponseEntity<AccountBalanceResponse> getBalance(@PathVariable("id") Integer id) {
		return ResponseEntity.ok(accountService.getBalance(id));
	}
	
	@GetMapping("/withdrawable-balance/{id}") 
	public Map<String, Double> getWithdrawableBalance(@PathVariable("id") int accountId) { 
		Optional<Double> balanceOpt = teacherBalanceBeforeService.getTeacherBalanceBefore30Days(accountId); 
		return Map.of("remaining", balanceOpt.orElse(0.0)); 
	}
}
