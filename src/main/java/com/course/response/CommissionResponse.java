package com.course.response;

import java.util.Date;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class CommissionResponse {

	private Integer id;
	private double commissionPercent;
	private Date createdAt;
	private Date applicableDate;
	
	private Integer accountId;
	private String fullname;
	private Date toDate;

}
