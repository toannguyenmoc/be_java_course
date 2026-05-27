package com.course.response;

import java.util.Date;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CertificateTypeResponse {
	private Integer id;
	private String name;
	 private Date createdAt; 
	 private Date updatedAt; 
}
