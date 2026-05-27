package com.course.service;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {
	@Autowired
	private JavaMailSender mailSender;

	@Value("${spring.mail.username}")
	private String fromEmail;

	public void sendVerificationEmail(String toEmail, String otp) {
		SimpleMailMessage message = new SimpleMailMessage();

		message.setFrom(fromEmail);
		message.setTo(toEmail);

		message.setSubject("Xác Minh Địa Chỉ Email - Mã OTP");
		message.setText(
				"Cảm ơn bạn đã đăng ký. Mã xác minh (OTP) của bạn là: " + otp + ". Mã này sẽ hết hạn trong 1 phút.");

		mailSender.send(message);
	}
	
	@Async("taskExecutor")
	public void sendFeedbackEmail(String userFullname, String userEmail, String content) {
        SimpleMailMessage message = new SimpleMailMessage();

        message.setFrom(userEmail);
        message.setTo(fromEmail);
        message.setSubject("Hệ thống nhận Góp ý/Liên hệ mới từ: " + userFullname);
        
        String emailBody = "Bạn nhận được tin nhắn mới từ khách hàng:\n\n" +
                           "Họ tên: " + userFullname + "\n" +
                           "Email: " + userEmail + "\n" +
                           "Nội dung:\n" + content;

        message.setText(emailBody);
        mailSender.send(message);
    }
	
	@Async("taskExecutor")
	public void sendRejectionEmail(String toEmail, String fullname, String reason) {
	    SimpleMailMessage message = new SimpleMailMessage();
	    message.setTo(toEmail);
	    message.setSubject("THÔNG BÁO: Hồ sơ giảng viên cần bổ sung");
	    message.setText("Xin chào " + fullname + ",\n\n" +
	            "Hồ sơ đăng ký giảng viên của bạn chưa đạt yêu cầu vì lý do sau:\n" +
	            "\"" + reason + "\"\n\n" +
	            "Vui lòng đăng nhập vào hệ thống, cập nhật lại thông tin và gửi lại đơn đăng ký.\n\n" +
	            "Trân trọng,\nAdmin Team.");
	    mailSender.send(message);
	}
	
	@Async("taskExecutor")
	public void sendApprovalEmail(String toEmail, String fullname) {
        SimpleMailMessage message = new SimpleMailMessage();
        
        message.setTo(toEmail);
        message.setSubject("THÔNG BÁO: Hồ sơ giảng viên đã được duyệt!");
        message.setText("Xin chào " + fullname + ",\n\n" +
                "Chúc mừng! Hồ sơ đăng ký trở thành giảng viên của bạn đã được Admin phê duyệt.\n" +
                "Hiện tại tài khoản của bạn đã được nâng cấp lên quyền Giảng Viên (Teacher).\n\n" +
                "Vui lòng đăng nhập lại để bắt đầu tạo khóa học.\n\n" +
                "Trân trọng,\n" +
                "Đội ngũ Admin.");

        mailSender.send(message);
    }

	public void sendAccountVerificationEmail(String to, String verificationUrl) {
		try {
			MimeMessage message = mailSender.createMimeMessage();
			MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

			helper.setFrom(fromEmail);
			helper.setTo(to);
			helper.setSubject("Xác thực tài khoản của bạn");

			String htmlContent = "<h1>Chào mừng bạn đã đăng ký!</h1>"
					+ "<p>Vui lòng nhấp vào nút bên dưới để kích hoạt tài khoản của bạn.</p>" + "<a href=\""
					+ verificationUrl + "\" "
					+ "style=\"display: inline-block; padding: 10px 20px; font-size: 16px; color: white; background-color: #007bff; text-decoration: none; border-radius: 5px;\">"
					+ "Kích hoạt tài khoản" + "</a>" + "<p>Link này sẽ hết hạn sau 24 giờ.</p>";
//                               + "<p>Nếu bạn không thể nhấp vào nút, hãy sao chép và dán link sau vào trình duyệt:</p>"
//                               + "<p>" + verificationUrl + "</p>";

			helper.setText(htmlContent, true);

			mailSender.send(message);

		} catch (MessagingException e) {
			throw new RuntimeException("Lỗi khi gửi email xác thực: " + e.getMessage());
		}
	}

}
