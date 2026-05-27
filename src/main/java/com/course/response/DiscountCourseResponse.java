package com.course.response;

import java.util.Date;

import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class DiscountCourseResponse {
    private Integer id;
    private Integer accountId;
    private Integer courseId;
    private String courseTitle; 
    private Integer discountId;
    private String discountTitle; 
    private Integer quantity;
	private Date startDate;
	private Date endDate;
}
