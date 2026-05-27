package com.course.controller;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.FeedbackRequest;
import com.course.service.EmailService;

import io.swagger.v3.oas.annotations.parameters.RequestBody;

@RestController
@RequestMapping("/api/contact")
public class ContactController {
	
	 @Autowired
	    private EmailService emailService;

	    @PostMapping("/send-feedback")
	    public ResponseEntity<?> sendFeedback(@RequestBody FeedbackRequest  request) {
	        try {
	            emailService.sendFeedbackEmail(
	                request.getFullname(),
	                request.getEmail(),
	                request.getMessage()
	            );
	            return ResponseEntity.ok("Gửi góp ý thành công!");
	        } catch (Exception e) {
	            return ResponseEntity.status(500).body("Lỗi khi gửi mail: " + e.getMessage());
	        }
	    }
}
