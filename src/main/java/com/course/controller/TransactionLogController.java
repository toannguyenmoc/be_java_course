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

import com.course.enums.TransactionLogStatus;
import com.course.payload.ApiResponse;
import com.course.payload.PaginationResponse;
import com.course.request.ApproveWithdrawRequest;
import com.course.request.WithdrawRequest;
import com.course.response.TransactionLogResponse;
import com.course.service.iface.ITransactionLogService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/transaction-logs")
public class TransactionLogController {

    @Autowired
    private ITransactionLogService iTransactionLogService;

    // Lấy danh sách transaction logs có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<TransactionLogResponse>> getFilteredTransactionLogs(
            @RequestParam(name = "id", required = false) Integer id,
            @RequestParam(name = "transactionCode", required = false) String transactionCode,
            @RequestParam(name = "amount", required = false) Double amount,
            @RequestParam(name = "amountFrom", required = false) Double amountFrom,
            @RequestParam(name = "amountTo", required = false) Double amountTo,
            @RequestParam(name = "accountHolder", required = false) String accountHolder,
            @RequestParam(name = "accountBankNumber", required = false) String accountBankNumber,
            @RequestParam(name = "bankName", required = false) String bankName,
            @RequestParam(name = "bankTransactionCode", required = false) String bankTransactionCode,
            @RequestParam(name = "description", required = false) String description,
            @RequestParam(name = "createdFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            @RequestParam(name = "approvedFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date approvedFrom,
            @RequestParam(name = "approvedTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date approvedTo,
            @RequestParam(name = "status", required = false) Integer status,
            @RequestParam(name = "accountId", required = false) Integer accountId,
            Pageable pageable,
            @RequestParam(name = "courseRegistrationId", required = false) Integer courseRegistrationId,
            @RequestParam(name = "courseId", required = false) Integer courseId
    ) {
        return ResponseEntity.ok(iTransactionLogService.findAll(
                pageable,
                id,
                transactionCode,
                amount,
                amountFrom,
                amountTo,
                accountHolder,
                accountBankNumber,
                bankName,
                bankTransactionCode,
                description,
                createdFrom,
                createdTo,
                approvedFrom,
                approvedTo,
                status,
                accountId,
                courseRegistrationId,
                courseId
        ));
    }

    // Lấy chi tiết 1 transaction log
    @GetMapping("/{id}")
    public ResponseEntity<TransactionLogResponse> getTransactionLogById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iTransactionLogService.findById(id));
    }

    // Người dùng tạo yêu cầu rút tiền
    @PostMapping("/withdraw")
    public ResponseEntity<TransactionLogResponse> createWithdraw(@Valid @RequestBody WithdrawRequest request) {
        return ResponseEntity.ok(iTransactionLogService.createWithdraw(request));
    }

    // Admin duyệt yêu cầu rút tiền
    @PutMapping("/{id}/approve")
    public ResponseEntity<TransactionLogResponse> approveWithdraw(
            @PathVariable("id") Integer id,
            @Valid @RequestBody ApproveWithdrawRequest request
    ) {
        return ResponseEntity.ok(iTransactionLogService.approveWithdraw(id, request));
    }
    
    @GetMapping("/status")
    public ResponseEntity<List<TransactionLogStatus>> getAdminStatuses() {
        return ResponseEntity.ok(TransactionLogStatus.getAdminStatuses());
    }
    
    @DeleteMapping("/{accountId}/{transactionId}/cancel")
    public ResponseEntity<ApiResponse<String>> cancelWithdraw(
            @PathVariable Integer accountId,
            @PathVariable Integer transactionId) {
        iTransactionLogService.cancelWithdraw(accountId, transactionId);
        return ResponseEntity.ok(new ApiResponse<>(200, "Huỷ yêu cầu rút tiền thành công"));
    }

}
