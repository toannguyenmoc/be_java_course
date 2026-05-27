package com.course.request;

import lombok.Data;

@Data
public class FeedbackRequest {
	private String email;
	private String fullname;
	private String message;
}
