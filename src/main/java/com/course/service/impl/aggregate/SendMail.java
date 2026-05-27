package com.course.service.impl.aggregate;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class SendMail {

	private final JavaMailSender mailSender;

	public SendMail(JavaMailSender mailSender) {
		this.mailSender = mailSender;
	}

	@Async("taskExecutor") // Chạy trên thread riêng
	public void sendNewCommissionNotification(String toEmail, double commissionPercent, Date applicableDate) {
		try {
			SimpleMailMessage message = new SimpleMailMessage();
			message.setFrom("WebsiteCourse <canvampire55555@gmail.com>");
			message.setTo(toEmail);
			message.setSubject("Thông Báo: Thêm Commission Mới");

			SimpleDateFormat formatter = new SimpleDateFormat("EEEE, dd/MM/yyyy HH:mm:ss", new Locale("vi"));
			String formattedDate = formatter.format(applicableDate);

			String text = String.format(
					"Bộ phận quản trị của WebsiteCourse xin thông báo:\n"
							+ "Một commission mới đã được thêm với phần trăm: %.2f%%\n" + "Áp dụng từ: %s\n"
							+ "Xin các giảng viên chú ý theo dõi về sự thay đổi chiết khấu này",
					commissionPercent, formattedDate);
			message.setText(text);
			mailSender.send(message);

			System.out.println("Đã gửi email tới " + toEmail);
		} catch (Exception e) {
			System.err.println("Gửi email thất bại: " + e.getMessage());
		}
	}
	
	@Async("taskExecutor") 
	public void sendCourseLockedNotification(
	        String toEmail,
	        String instructorName,
	        String courseTitle,
	        String lockReason,
	        Date lockedAt
	) {
	    try {
	        SimpleMailMessage message = new SimpleMailMessage();
	        message.setFrom("WebsiteCourse <canvampire55555@gmail.com>");
	        message.setTo(toEmail);
	        message.setSubject("Thông báo: Khóa học của bạn đã bị khóa");

	        SimpleDateFormat formatter =
	                new SimpleDateFormat("EEEE, dd/MM/yyyy HH:mm:ss", new Locale("vi"));
	        String formattedDate = lockedAt != null
	                ? formatter.format(lockedAt)
	                : formatter.format(new Date());

	        String text = String.format(
	                "Kính gửi giảng viên %s,\n\n"
	              + "Bộ phận quản trị WebsiteCourse xin thông báo:\n\n"
	              + "Khóa học của bạn đã bị tạm khóa với thông tin như sau:\n"
	              + "- Tên khóa học: %s\n"
	              + "- Thời điểm khóa: %s\n"
	              + "- Lý do: %s\n\n"
	              + "Vui lòng kiểm tra lại nội dung khóa học và liên hệ bộ phận hỗ trợ "
	              + "nếu bạn cần thêm thông tin hoặc muốn gửi yêu cầu mở khóa.\n\n"
	              + "Trân trọng,\n"
	              + "WebsiteCourse",
	                instructorName,
	                courseTitle,
	                formattedDate,
	                lockReason != null ? lockReason : "Không có lý do cụ thể"
	        );

	        message.setText(text);
	        mailSender.send(message);

	        System.out.println("Đã gửi email thông báo khóa khóa học tới " + toEmail);

	    } catch (Exception e) {
	        System.err.println("Gửi email khóa khóa học thất bại: " + e.getMessage());
	    }
	}

	
	
}
