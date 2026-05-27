package com.course.request;

import lombok.Data;

@Data
public class ApprovalRequest {
	private boolean approved;
    private String reason; 
}
