package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.ApproveWithdrawRequest;
import com.course.request.WithdrawRequest;
import com.course.response.TransactionLogResponse;

@Service
public interface ITransactionLogService {

    // Lấy danh sách có filter + phân trang
    PaginationResponse<TransactionLogResponse> findAll(
            Pageable pageable,
            Integer id,
            String transactionCode,
            Double amount,
            Double amountFrom,
            Double amountTo,
            String accountHolder,
            String accountBankNumber,
            String bankName,
            String bankTransactionCode,
            String description,
            Date createdFrom,
            Date createdTo,
            Date approvedFrom,
            Date approvedTo,
            Integer status,
            Integer accountId,
            Integer courseRegistrationId,
            Integer courseId
    );

    // Lấy chi tiết theo id
    TransactionLogResponse findById(Integer id);

    // Người dùng tạo yêu cầu rút tiền
    TransactionLogResponse createWithdraw(WithdrawRequest request);

    // Admin duyệt yêu cầu rút tiền
    TransactionLogResponse approveWithdraw(Integer id, ApproveWithdrawRequest request);
    
    void cancelWithdraw(Integer accountId, Integer transactionId);
}
