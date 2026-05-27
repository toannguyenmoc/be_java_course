package com.course.service.impl;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.enums.TransactionLogStatus;
import com.course.exception.BadRequestException;
import com.course.exception.ResourceNotFoundException;
import com.course.mapper.TransactionLogMapper;
import com.course.model.Account;
import com.course.model.CourseRegistration;
import com.course.model.TransactionLog;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountRepository;
import com.course.repository.TransactionLogRepository;
import com.course.request.ApproveWithdrawRequest;
import com.course.request.WithdrawRequest;
import com.course.response.TransactionLogResponse;
import com.course.service.QrService;
import com.course.service.filter.FTransactionLogService;
import com.course.service.iface.ITransactionLogService;
import com.course.util.TransactionCodeGenerator;

import lombok.RequiredArgsConstructor;

@Service
@RequiredArgsConstructor
public class TransactionLogService implements ITransactionLogService {

	private final TransactionLogRepository transactionLogRepository;
	private final TransactionLogMapper transactionLogMapper;
	private final AccountRepository accountRepository;
	private final QrService qrService;
	
	/**
	 * Người dùng tạo yêu cầu rút tiền
	 */
	@Override
	public TransactionLogResponse createWithdraw(WithdrawRequest request) {

		boolean hasPending = transactionLogRepository.existsByAccountIdAndStatus(request.getAccountId(),
				TransactionLogStatus.PENDING.getStatus());
		
		if (hasPending) {
			throw new BadRequestException("Bạn đang có yêu cầu rút tiền chờ duyệt, không thể tạo thêm");
		}

		Double currentBalance = accountRepository.findBalanceById(request.getAccountId());

		if (request.getAmount() > currentBalance) {
			throw new BadRequestException("Số dư không đủ để rút số tiền này");
		}
		if (request.getAmount() < 1_000) {
			throw new BadRequestException("Số tiền rút tối thiểu là 1,000 VND");
		}
		if (request.getAmount() > 10_000_000) {
			throw new BadRequestException("Số tiền rút tối đa là 10,000,000 VND");
		}

		TransactionLog log = transactionLogMapper.toEntity(request);
		log.setTransactionCode(TransactionCodeGenerator.generateTransactionCode());
		log.setTransactionStatus(TransactionLogStatus.PENDING); // mặc định trạng thái chờ duyệt
		TransactionLog saved = transactionLogRepository.save(log);
		return transactionLogMapper.toResponse(saved);
	}

	/**
	 * Admin duyệt yêu cầu rút tiền
	 */
	@Override
	public TransactionLogResponse approveWithdraw(Integer id, ApproveWithdrawRequest request) {
		TransactionLog log = transactionLogRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("TransactionLog not found"));

		// Chỉ xử lý khi đang PENDING
		if (log.getTransactionStatus() != TransactionLogStatus.PENDING) {
			throw new BadRequestException("Yêu cầu này đã được xử lý, không thể duyệt lại");
		}

		Account account = log.getAccount();
		int newStatus = request.getStatus();

		switch (TransactionLogStatus.fromStatus(newStatus)) {
		case APPROVED:
			if (account.getBlance() < log.getAmount()) {
				throw new BadRequestException("Số dư tài khoản không đủ để thực hiện giao dịch");
			}
			account.setBlance(account.getBlance() - log.getAmount());
			accountRepository.save(account);
			log.setTransactionStatus(TransactionLogStatus.APPROVED);
			break;

		case REJECTED:
			log.setTransactionStatus(TransactionLogStatus.REJECTED);
			break;

		case FAILED:
			log.setTransactionStatus(TransactionLogStatus.FAILED);
			break;

		default:
			throw new BadRequestException("Trạng thái duyệt không hợp lệ cho Admin");
		}

		log.setApprovedAt(new Date());
		log.setDescription(request.getDescription());

		TransactionLog updated = transactionLogRepository.save(log);
		return transactionLogMapper.toResponse(updated);
	}

	/**
	 * Lấy danh sách có filter + phân trang
	 */
	@Override
	public PaginationResponse<TransactionLogResponse> findAll(Pageable pageable, Integer id, String transactionCode,
			Double amount, Double amountFrom, Double amountTo, String accountHolder, String accountBankNumber,
			String bankName, String bankTransactionCode, String description, Date createdFrom, Date createdTo,
			Date approvedFrom, Date approvedTo, Integer status, Integer accountId, Integer courseRegistrationId, Integer courseId) {
		Specification<TransactionLog> spec = FTransactionLogService.filterSpec(id, transactionCode, amount, amountFrom,
				amountTo, accountHolder, accountBankNumber, bankName, bankTransactionCode, description, createdFrom,
				createdTo, approvedFrom, approvedTo, status, accountId, courseRegistrationId, courseId);

		Page<TransactionLog> pageResult = transactionLogRepository.findAll(spec, pageable);
		List<TransactionLogResponse> dtos = transactionLogMapper.toResponseList(pageResult.getContent());

		return PaginationResponse.<TransactionLogResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
	}

	/**
	 * Lấy chi tiết theo id
	 */
	@Override
	public TransactionLogResponse findById(Integer id) {
		TransactionLog log = transactionLogRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("TransactionLog not found"));
		TransactionLogResponse logResponse = transactionLogMapper.toResponse(log);
		
		String encodedDescription = URLEncoder.encode("Chi trả doanh thu cho giảng viên", StandardCharsets.UTF_8);
		
		String qrImage = qrService.createQr(encodedDescription, log.getBankName(), log.getAccountBankNumber(), log.getAmount()).join();
		logResponse.setQrImage(qrImage);
		return logResponse;
	}

	/**
	 * Người dùng huỷ yêu cầu rút tiền
	 */
	@Override
	public void cancelWithdraw(Integer accountId, Integer transactionId) {
		TransactionLog log = transactionLogRepository.findById(transactionId)
				.orElseThrow(() -> new ResourceNotFoundException("Transaction not found"));

		if (!log.getAccount().getId().equals(accountId)) {
			throw new BadRequestException("Không có quyền huỷ yêu cầu này");
		}

		if (log.getStatus() != TransactionLogStatus.PENDING.getStatus()) {
			throw new BadRequestException("Chỉ có thể huỷ yêu cầu đang chờ duyệt");
		}

		log.setStatus(TransactionLogStatus.CANCELED.getStatus()); // 4 = đã huỷ
		log.setDescription("Giảng viên đã huỷ yêu cầu");
		log.setApprovedAt(new Date()); // thời điểm huỷ
		transactionLogRepository.save(log);
	}

	//function them log cộng tiền vào ví giảng viên khi học viên thanh toán khóa học
	public boolean createTransactionLogForInstructor(Integer instructorAccountId, Double amount, String transactionCode, String description, Integer courseRegistrationId) {
	    
		Account instructorAccount = accountRepository.findById(instructorAccountId)
	            .orElseThrow(() -> new ResourceNotFoundException("Account not found with id: " + instructorAccountId));
		CourseRegistration courseRegistration = new CourseRegistration();
		courseRegistration.setId(courseRegistrationId);
		
		TransactionLog log = new TransactionLog();
		log.setAccount(instructorAccount);
		log.setAmount(amount);	
		log.setTransactionCode(transactionCode);
		log.setCourseRegistration(courseRegistration); 
		log.setDescription(description);
		log.setStatus(TransactionLogStatus.ENROLLMENT_INCOME.getStatus());

	    
	    transactionLogRepository.save(log);
		



		return true;
	}

}
