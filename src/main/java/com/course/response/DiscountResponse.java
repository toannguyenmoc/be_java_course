package com.course.response;

import java.util.Date;
import java.util.List;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class DiscountResponse {

	private Integer id;
	private String title;
	private String discountCode;
	private String description;
	private double discountPercent;
	private Date createdAt;
	private Date updatedAt;
	private boolean active;
    private Boolean defaultDiscount;
    
	private Integer accountId;
    private String accountName; 
    private List<DiscountCourseResponse> discountCourses;

}
