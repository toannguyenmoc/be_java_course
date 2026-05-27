package com.course.controller;

import java.util.Date;
import java.util.Map;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import com.course.payload.PaginationResponse;
import com.course.request.AccountBankRequest;
import com.course.response.AccountBankResponse;
import com.course.service.iface.IAccountBankService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/account-banks")
public class AccountBankController {

    @Autowired
    private IAccountBankService accountBankService;

    // Lấy danh sách account banks có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<AccountBankResponse>> getFilteredAccountBanks(
            @RequestParam(name = "bankCode", required = false) String bankCode,
            @RequestParam(name = "bankName", required = false) String bankName,
            @RequestParam(name = "accountNumber", required = false) String accountNumber,
            @RequestParam(name = "accountHolder", required = false) String accountHolder, 
            @RequestParam(name = "createdFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            @RequestParam(name = "defaultBank", required = false) Boolean defaultBank,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(accountBankService.findAll(
                pageable,
                bankCode,
                bankName,
                accountNumber,
                accountHolder,
                createdFrom,
                createdTo,
                defaultBank,
                accountId
        ));
    }

    // Lấy chi tiết 1 account bank
    @GetMapping("/{id}")
    public ResponseEntity<AccountBankResponse> getAccountBankById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(accountBankService.findById(id));
    }

    // Tạo mới account bank
    @PostMapping
    public ResponseEntity<AccountBankResponse> createAccountBank(@Valid @RequestBody AccountBankRequest request) {
        return ResponseEntity.ok(accountBankService.create(request));
    }

    // Cập nhật account bank
    @PutMapping("/{id}")
    public ResponseEntity<AccountBankResponse> updateAccountBank(
            @PathVariable("id") Integer id,
            @Valid @RequestBody AccountBankRequest request
    ) {
        return ResponseEntity.ok(accountBankService.update(id, request));
    }

    // Xóa account bank
    @DeleteMapping("/{id}")
    public ResponseEntity<AccountBankResponse> deleteAccountBank(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(accountBankService.deleteById(id));
    }
    @GetMapping("/check-exists")
    public ResponseEntity<?> checkAccountNumberExists(
            @RequestParam Integer accountId,
            @RequestParam String accountNumber,
            @RequestParam(required = false) Integer excludeId
    ) {
        boolean exists = accountBankService
                .checkAccountNumberExists(accountId, accountNumber, excludeId);

        return ResponseEntity.ok(Map.of("exists", exists));
    }

}
