package com.course.controller;

import java.time.LocalDateTime;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

import org.apache.http.HttpStatus;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.view.RedirectView;

import com.course.payload.ApiResponse;
import com.course.repository.AccountRepository;
import com.course.exception.AccountLockedException;
import com.course.exception.DuplicateResourceException;
import com.course.model.Account;
import com.course.request.ChangePasswordRequest;
import com.course.request.ForgotPasswordRequest;
import com.course.request.LoginRequest;
import com.course.request.OtpVerificationRequest;
import com.course.request.RegisterRequest;
import com.course.request.ResetPasswordRequest;
import com.course.response.AccountResponse;
import com.course.response.AccountStatusResponse;
import com.course.response.JwtResponse;
import com.course.service.EmailService;
import com.course.service.GenerateOtpService;
import com.course.service.iface.IAccountService;
import com.course.service.iface.IAuthService;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {
	private final AccountRepository accountRepository;
	public final IAccountService accountService;
	public final IAuthService authService;
	public final EmailService emailService;
	public final GenerateOtpService generateOtp;
	
	 @Value("${app.course.frontendLoginUrl}")
	  private String frontendLoginUrl;

	private final Map<String, ResetOtpData> resetOtpStorage = new HashMap<>();

	
	private static class ResetOtpData {
        String otp;
        LocalDateTime expiryTime;

        public ResetOtpData(String otp, LocalDateTime expiryTime) {
            this.otp = otp;
            this.expiryTime = expiryTime;
        }
    }
	
	@GetMapping("/verify-account")
    public RedirectView verifyAccount(@RequestParam("token") String token) {
        boolean isVerified = authService.verifyAccount(token);
        
        if (isVerified) {
           
            String successUrl = frontendLoginUrl + "?verified=true";
            return new RedirectView(successUrl);
        } else {
            String errorUrl = frontendLoginUrl + "?error=verification_failed";
            return new RedirectView(errorUrl);
        }
    }

	@PostMapping("/login-admin")
    public ResponseEntity<?> authenticateAdmin(@RequestBody LoginRequest loginRequest, HttpServletResponse response,HttpServletRequest request) {
        String email = loginRequest.getEmail();

        try {
            if (!accountService.existsByEmail(email)) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND)
                        .body(new ApiResponse<>(404, "Email không tồn tại trong hệ thống."));
            }

            JwtResponse jwtResponse = authService.authenticate(loginRequest, response);

            if (jwtResponse != null) {
                if (accountService.isAdmin(email)) {
                    return ResponseEntity.ok()
                            .header("Authorization", "Bearer " + jwtResponse.getToken())
                            .body(jwtResponse);
                } else {
                    return ResponseEntity.status(HttpStatus.SC_FORBIDDEN)
                            .body(new ApiResponse<>(403, "Bạn không có quyền truy cập."));
                }
            }

            
            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED)
                    .body(new ApiResponse<>(401, "Xác thực thất bại."));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED)
                    .body(new ApiResponse<>(401, "Mật khẩu không chính xác."));

        } catch (AccountLockedException e) {
            return ResponseEntity.status(HttpStatus.SC_FORBIDDEN)
                    .body(new ApiResponse<>(403, "Tài khoản đã bị khóa. Vui lòng liên hệ Admin."));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi hệ thống: " + e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> authenticate(@RequestBody LoginRequest loginRequest, HttpServletResponse response, HttpServletRequest request) {
        String email = loginRequest.getEmail();

        try {
            if (!accountService.existsByEmail(email)) {
                return ResponseEntity.status(HttpStatus.SC_NOT_FOUND)
                        .body(new ApiResponse<>(404, "Email không tồn tại trong hệ thống."));
            }

            JwtResponse jwtResponse = authService.authenticate(loginRequest, response);

            if (jwtResponse != null) {
                if (!accountService.isAdmin(email)) {
                    return ResponseEntity.ok()
                            .header("Authorization", "Bearer " + jwtResponse.getToken())
                            .body(jwtResponse);
                } else {
                    return ResponseEntity.status(HttpStatus.SC_FORBIDDEN)
                            .body(new ApiResponse<>(403, "Tài khoản quản trị không được đăng nhập tại đây."));
                }
            }

            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED)
                    .body(new ApiResponse<>(401, "Xác thực thất bại."));

        } catch (BadCredentialsException e) {
            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED)
                    .body(new ApiResponse<>(401, "Mật khẩu không chính xác."));

        } catch (AccountLockedException e) {
            return ResponseEntity.status(HttpStatus.SC_FORBIDDEN)
                    .body(new ApiResponse<>(403, e.getMessage()));

        } catch (DuplicateResourceException e) {
            return ResponseEntity.status(HttpStatus.SC_CONFLICT)
                    .body(new ApiResponse<>(409, e.getMessage()));

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .body(new ApiResponse<>(500, "Lỗi hệ thống nội bộ."));
        }
    }
    
    @GetMapping("/check-status")
    public ResponseEntity<AccountStatusResponse> checkStatus(@RequestParam String email) {
        return ResponseEntity.ok(accountService.checkAccountStatus(email));
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@RequestBody RegisterRequest request) {
        try {
            if (request.getRoleId() != 2 && request.getRoleId() != 3) {
                return ResponseEntity.badRequest().body("Vai trò không hợp lệ (Chỉ chấp nhận Teacher hoặc Student)");
            }
            
            AccountResponse account = accountService.register(request);
            
            return ResponseEntity.ok(account);
            
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body("Lỗi hệ thống: " + e.getMessage());
        }
    }
    
    @GetMapping("/check-email")
    public ResponseEntity<Map<String, Boolean>> checkEmail(@RequestParam String email) {
        boolean exists = accountService.existsByEmail(email);
        return ResponseEntity.ok(Collections.singletonMap("exists", exists));
    }


    @PostMapping("/refresh")
    public ResponseEntity<?> refreshToken(HttpServletRequest request, HttpServletResponse response) {
        var accessToken = authService.refreshToken(request, response);

        if (accessToken != null) {
            return ResponseEntity.ok(Map.of("token", accessToken));
        }
        
        return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED).body("Invalid Refresh Token");
    }

	@PostMapping("/logout")
	public ResponseEntity<?> logout(HttpServletRequest request, HttpServletResponse response) {
		authService.logout(request, response);
		return ResponseEntity.ok("Logged Out Successfully");
	}
	
	@PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@Valid @RequestBody ForgotPasswordRequest request) {
        String email = request.getEmail();
        Optional<Account> account = accountRepository.findByEmail(email);
        
        if (!accountService.existsByEmail(email)) {
            return ResponseEntity.status(HttpStatus.SC_NOT_FOUND)
                    .body(new ApiResponse<>(404, "Email không tồn tại trong hệ thống."));
        }
        if (account.get().getProvider() != "NORMAL") {
        	 return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                     .body(new ApiResponse<>(400, "Tài khoản login qua google"));
        }

        String otp = generateOtp.generateOtp();
        LocalDateTime expiryTime = LocalDateTime.now().plusMinutes(2); 

        resetOtpStorage.put(email, new ResetOtpData(otp, expiryTime));

        emailService.sendVerificationEmail(email, otp); 

        return ResponseEntity.ok("Mã OTP khôi phục mật khẩu đã được gửi đến " + email);
    }

	@PostMapping("/verify-reset-otp")
    public ResponseEntity<?> verifyResetOtp(@RequestBody OtpVerificationRequest request) {
        String email = request.getEmail();
        String providedOtp = request.getOtp();

        ResetOtpData storedData = resetOtpStorage.get(email);

        if (storedData == null) {
            return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST).body("Yêu cầu không tồn tại hoặc đã hết hạn.");
        }

        if (LocalDateTime.now().isAfter(storedData.expiryTime)) {
            resetOtpStorage.remove(email);
            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED).body("Mã OTP đã hết hạn.");
        }

        if (storedData.otp.equals(providedOtp)) {
            return ResponseEntity.ok("OTP hợp lệ. Vui lòng nhập mật khẩu mới.");
        } else {
            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED).body("Mã OTP không chính xác.");
        }
    }
	
	@PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        String email = request.getEmail();
        String otp = request.getOtp(); 
        String newPassword = request.getNewPassword();
        String confirmPassword = request.getConfirmPassword();

        ResetOtpData storedData = resetOtpStorage.get(email);
        if (storedData == null || !storedData.otp.equals(otp)) {
            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED).body("Phiên giao dịch không hợp lệ hoặc OTP sai.");
        }
        if (LocalDateTime.now().isAfter(storedData.expiryTime)) {
            return ResponseEntity.status(HttpStatus.SC_UNAUTHORIZED).body("Mã OTP đã hết hạn.");
        }

        // Validate mật khẩu
        if (!newPassword.equals(confirmPassword)) {
            return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
                    .body(new ApiResponse<>(400, "Mật khẩu xác nhận không khớp."));
        }

        try {
            // Gọi Service update mật khẩu (đã mã hóa password trong service)
            accountService.updatePassword(email, newPassword);

            // Xóa OTP khỏi bộ nhớ sau khi thành công
            resetOtpStorage.remove(email);

            return ResponseEntity.ok("Đổi mật khẩu thành công. Vui lòng đăng nhập lại.");

        } catch (Exception e) {
            e.printStackTrace();
            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
                    .body("Lỗi khi cập nhật mật khẩu.");
        }
    }
	
	 @PostMapping("/change-password")
	    public ResponseEntity<?> changePassword(@RequestBody ChangePasswordRequest request) {
	        try {
	            accountService.changePassword(request);
	            return ResponseEntity.ok("Đổi mật khẩu thành công. Vui lòng đăng nhập lại.");
	        } catch (RuntimeException e) {
	            return ResponseEntity.status(HttpStatus.SC_BAD_REQUEST)
	                    .body(new ApiResponse<>(400, e.getMessage()));
	        } catch (Exception e) {
	            return ResponseEntity.status(HttpStatus.SC_INTERNAL_SERVER_ERROR)
	                    .body(new ApiResponse<>(500, "Lỗi hệ thống khi đổi mật khẩu"));
	        }
	    }

}
