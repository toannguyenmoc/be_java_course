package com.course.response.aggregate;

import java.util.Date;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CertificateInfoResponse {

	private Integer courseRegistrationId;
	private String studentName;
	
	private String courseName;
	private String instructor;
	
	private Date completedAt;
}
