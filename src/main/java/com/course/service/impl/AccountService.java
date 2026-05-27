package com.course.service.impl;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Date;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import com.course.enums.TransactionLogStatus;
import com.course.exception.AccountLockedException;
import com.course.exception.ResourceNotFoundException;
import com.course.mapper.AccountMapper;
import com.course.model.Account;
import com.course.model.Role;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountRepository;
import com.course.repository.RoleRepository;
import com.course.repository.TransactionLogRepository;
import com.course.request.AccountRequest;
import com.course.request.ChangePasswordRequest;
import com.course.request.RegisterRequest;
import com.course.response.AccountResponse;
import com.course.response.AccountStatusResponse;
import com.course.response.aggregate.AccountBalanceResponse;
import com.course.service.EmailService;
import com.course.service.JwtService;
import com.course.service.TempImageService;
import com.course.service.filter.FAccountService;
import com.course.service.iface.IAccountService;
import com.course.util.S3Util;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@Service
@RequiredArgsConstructor
public class AccountService implements IAccountService {
	private final AccountRepository accountRepository;
	private final PasswordEncoder passwordEncoder;
	private final AccountMapper accountMapper;
	private final RoleRepository roleRepository;
	private final TransactionLogRepository transactionLogRepository;
	private final EmailService emailService;
	private final JwtService jwtService;
	private final S3Util s3Util;
	private final TempImageService tempImageService;

	@Override
	@Transactional
	public AccountResponse register(RegisterRequest account) {
		if (accountRepository.existsByEmail(account.getEmail())) {
			throw new RuntimeException("Email này đã được sử dụng!");
		}

		Account accountEntity = accountMapper.toEntityRegister(account);
		accountEntity.setPassword(passwordEncoder.encode(account.getPassword()));

		accountEntity.setActive(false);
		accountEntity.setProvider("NORMAL");

		Account savedAccount = accountRepository.save(accountEntity);
		String verificationToken = jwtService.generateVerificationToken(savedAccount.getId().toString());

		String verificationUrl = "http://localhost:8080/api/auth/verify-account?token=" + verificationToken;

		emailService.sendAccountVerificationEmail(savedAccount.getEmail(), verificationUrl);

		return accountMapper.toResponse(savedAccount);
	}

	@Override
	public Account findOrCreateAccount(String email, String fullname) {
		Account account = accountRepository.findByEmail(email).orElseGet(() -> {
			Account newAccount = new Account();
			newAccount.setEmail(email);
			newAccount.setFullname(fullname);
			newAccount.setActive(true);
			newAccount.setProvider("GOOGLE");
			Role defaultRole = roleRepository.findByRoleName("STUDENT")
					.orElseThrow(() -> new RuntimeException("Default role STUDENT not found"));
			newAccount.setRole(defaultRole);
			return accountRepository.save(newAccount);
		});

		if (!account.isActive()) {
			throw new AccountLockedException("Tài khoản của bạn đã bị khóa.");
		}
		return account;
	}

	@Override
	public PaginationResponse<AccountResponse> findAll(Pageable pageable, String email, String fullname, String phone,
			Boolean gender, Date birthday, Date createdAt, Boolean active, String provider, Integer roleId) {
		Specification<Account> spec = FAccountService.filterSpec(email, fullname, phone, gender, birthday, createdAt,
				active, provider, roleId);

		Page<Account> pageResult = accountRepository.findAll(spec, pageable);
		List<AccountResponse> dtos = accountMapper.toResponseList(pageResult.getContent());

		return PaginationResponse.<AccountResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
	}

	@Override
	public AccountResponse findById(Integer id) {
		Account account = accountRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Account not found"));
		return accountMapper.toResponse(account);
	}

	private static final String S3_BASE_URL = "https://my-course-image.s3.ap-southeast-1.amazonaws.com/images/public/";

	@Transactional
	public AccountResponse update2(Integer id, AccountRequest request) {
	    Account existingAccount = accountRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Account not found"));

	    // 2. GIỮ LẠI KEY ẢNH CŨ (Quan trọng: Xử lý null ngay tại đây)
	    // Nếu trong DB là null thì gán là null, không thì lấy string
	    String oldImageKey = existingAccount.getAvatarUrl();

	    // 3. Map thông tin text (Tên, SĐT,...)
	    // Mapper có thể sẽ gán request.getAvatarUrl() (là null hoặc temp key) vào existingAccount
	    // Nên ta mặc kệ nó, lát nữa sẽ set lại avatarUrl chuẩn sau.
	    accountMapper.updateAccountFromRequest(request, existingAccount);

	    // 4. Lấy key ảnh gửi lên từ request
	    String incomingImage = request.getAvatarUrl();

	    // -- LOGIC CHECK ẢNH --
	    // Check 1: Có phải link S3 cũ (đã có sẵn) không? (Thay S3_BASE_URL bằng prefix thực tế của bạn)
	    boolean isPresignedPublicUrl = incomingImage != null 
	            && incomingImage.startsWith(S3_BASE_URL);

	    // Check 2: Có phải là yêu cầu update ảnh mới không?
	    // Điều kiện: Có chuỗi gửi lên + Không phải chuỗi rỗng + Không phải link cũ
	    boolean shouldUpdateImage = incomingImage != null 
	            && !incomingImage.trim().isEmpty() 
	            && !isPresignedPublicUrl;

	    if (shouldUpdateImage) {
	        try {
	            // A. Xác nhận ảnh mới (Temp -> Public)
	            String formId = String.valueOf(existingAccount.getId());
	            String officialKey = tempImageService.confirmImage(formId, incomingImage,
	                    TempImageService.Visibility.PUBLIC);
	            
	            // Nếu confirm thành công (có key trả về)
	            if (officialKey != null && !officialKey.isEmpty()) {
	                existingAccount.setAvatarUrl(officialKey);

	                // B. Xóa ảnh cũ (FIX LỖI KEY MUST NOT BE NULL TẠI ĐÂY)
	                // Chỉ xóa khi: Có ảnh cũ + Ảnh cũ khác rỗng + Ảnh cũ khác ảnh mới
	                if (oldImageKey != null && !oldImageKey.trim().isEmpty() && !oldImageKey.equals(officialKey)) {
	                    try {
	                        s3Util.deleteFile(oldImageKey);
	                        log.info("Đã xóa avatar cũ: {}", oldImageKey);
	                    } catch (Exception ex) {
	                        // Bắt lỗi xóa file lẻ để không làm rollback cả transaction
	                        log.warn("Không thể xóa ảnh cũ (có thể file không tồn tại trên S3): {}", ex.getMessage());
	                    }
	                }
	            } else {
	                // Service trả về null -> Revert về ảnh cũ
	                existingAccount.setAvatarUrl(oldImageKey);
	            }
	        } catch (Exception e) {
	            log.error("Lỗi khi xử lý avatar mới: {}", e.getMessage());
	            // Gặp lỗi -> Revert về ảnh cũ cho an toàn
	            existingAccount.setAvatarUrl(oldImageKey);
	        }
	    } else {
	        // -- TRƯỜNG HỢP KHÔNG CÓ ẢNH MỚI (hoặc FE gửi null/rỗng) --
	        
	        // Logic 1: Nếu bạn muốn "Gửi rỗng/null nghĩa là KHÔNG ĐỔI gì cả" (Giữ nguyên ảnh cũ)
	        // Đây là cách an toàn nhất tránh mất ảnh oan.
	        existingAccount.setAvatarUrl(oldImageKey);
	        log.info("Không có ảnh mới hợp lệ, giữ nguyên avatar cũ.");

	        /* 
	        // Logic 2 (Tùy chọn): Nếu bạn muốn "Gửi rỗng nghĩa là XÓA LUÔN avatar" (Về null)
	        // Mở comment đoạn này nếu muốn tính năng xóa avatar:
	        if (incomingImage != null && incomingImage.trim().isEmpty() && oldImageKey != null) {
	             existingAccount.setAvatarUrl(null); // Set DB về null
	             s3Util.deleteFile(oldImageKey);     // Xóa ảnh trên S3
	             log.info("Người dùng đã xóa avatar");
	        } else {
	             existingAccount.setAvatarUrl(oldImageKey); // Còn lại thì giữ nguyên
	        }
	        */
	    }

	    // 5. Lưu và trả về
	    Account updatedAccount = accountRepository.save(existingAccount);
	    return mapToResponse(updatedAccount);
	}
	

	private AccountResponse mapToResponse(Account entity) {
		AccountResponse response = accountMapper.toResponse(entity);
		response.setAvatarUrl(generateS3Url(entity.getAvatarUrl()));
		return response;
	}

	private String generateS3Url(String s3Key) {
		if (s3Key != null && !s3Key.isEmpty()) {
			try {
				return s3Util.generatePresignedGetUrl(s3Key).toString();
			} catch (Exception e) {
				System.err.println("Error generating presigned url for key [" + s3Key + "]: " + e.getMessage());
				return null;
			}
		}
		return null;
	}

	@Override
	public AccountResponse deleteById(Integer id) {
		AccountResponse dto = findById(id);
		accountRepository.deleteById(id);
		return dto;
	}

	@Override
	public List<AccountResponse> findAllStudents() {
		List<Account> students = accountRepository.findByRole_RoleNameIgnoreCase("student");
		return accountMapper.toResponseList(students);
	}

	@Override
	public List<AccountResponse> findAllTeachers() {
		List<Account> teachers = accountRepository.findByRole_RoleNameIgnoreCase("teacher");
		return accountMapper.toResponseList(teachers);
	}

	@Override
	public void deleteAllStudents() {
		List<Account> students = accountRepository.findByRole_RoleNameIgnoreCase("student");
		accountRepository.deleteAll(students);
	}

	@Override
	public void deleteAllTeachers() {
		List<Account> teachers = accountRepository.findByRole_RoleNameIgnoreCase("teacher");
		accountRepository.deleteAll(teachers);
	}

	@Override
	public AccountResponse blockAccount(Integer id) {
		Account account = accountRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Account not found"));

		account.setActive(!account.isActive());
		Account updated = accountRepository.save(account);

		return accountMapper.toResponse(updated);
	}

	@Override
	public boolean isAdmin(String email) {
		if (email == null || email.trim().isEmpty()) {
			return false;
		}

		return accountRepository.existsByEmailAndRole_RoleName(email, "ADMIN");
	}

	@Override
	public AccountBalanceResponse getBalance(Integer id) {
		Account account = accountRepository.findById(id).orElseThrow(() -> new RuntimeException("Account not found"));

		boolean hasPending = transactionLogRepository.existsByAccountIdAndStatus(account.getId(),
				TransactionLogStatus.PENDING.getStatus());

		return accountMapper.toBalanceResponse(account, hasPending);
	}

	@Override
	public void updatePassword(String email, String newPassword) {
		Account account = accountRepository.findByEmail(email)
				.orElseThrow(() -> new RuntimeException("Không tìm thấy tài khoản"));

		account.setPassword(passwordEncoder.encode(newPassword));
		accountRepository.save(account);
	}

	@Override
	public boolean existsByEmail(String email) {
		return accountRepository.existsByEmail(email);
	}

	public AccountStatusResponse checkAccountStatus(String email) {
		Optional<Account> account = accountRepository.findByEmail(email);
		if (account.isEmpty()) {
			return new AccountStatusResponse(false, false);
		}
		return new AccountStatusResponse(true, account.get().isActive());
	}

	@Override
	public void changePassword(ChangePasswordRequest request) {
		var account = accountRepository.findByEmail(request.getEmail())
				.orElseThrow(() -> new RuntimeException("Email không tồn tại"));

		if (!passwordEncoder.matches(request.getCurrentPassword(), account.getPassword())) {
			throw new RuntimeException("Mật khẩu hiện tại không chính xác");
		}

		if (!request.getNewPassword().equals(request.getConfirmPassword())) {
			throw new RuntimeException("Mật khẩu xác nhận không khớp");
		}

		account.setPassword(passwordEncoder.encode(request.getNewPassword()));
		accountRepository.save(account);
	}
	
	
	@Override
	@Transactional
	public AccountResponse update(Integer id, AccountRequest request) {

	    Account account = accountRepository.findById(id)
	            .orElseThrow(() -> new ResourceNotFoundException("Tài khoản không tồn tại"));

	    String oldImageKey = account.getAvatarUrl();
	    String incomingImage = request.getAvatarUrl();

	    boolean isPublicUrl = incomingImage != null
	            && incomingImage.startsWith("https://my-course-image.s3.ap-southeast-1.amazonaws.com/images/public/");

	    boolean shouldUpdateImage = incomingImage != null
	            && !incomingImage.isBlank()
	            && !isPublicUrl;

	    if (shouldUpdateImage) {
	        try {
	            String officialKey = tempImageService.confirmImage(
	                    String.valueOf(account.getId()),
	                    incomingImage,
	                    TempImageService.Visibility.PUBLIC
	            );

	            account.setAvatarUrl(officialKey);

	            if (oldImageKey != null && !oldImageKey.isEmpty()) {
	                s3Util.deleteFile(oldImageKey);
	                log.info("Đã xóa avatar cũ trên S3: {}", oldImageKey);
	            }

	        } catch (Exception e) {
	            log.error("Lỗi xử lý avatar account: {}", e.getMessage());
	        }
	    } else {
	        log.info("Giữ nguyên avatar cũ, không xử lý lại.");
	    }

	    account.setFullname(request.getFullname());
	    account.setGender(request.getGender());
	    account.setBirthday(request.getBirthday());

	    Account saved = accountRepository.save(account);
	    return accountMapper.toResponse(saved);
	}


}
