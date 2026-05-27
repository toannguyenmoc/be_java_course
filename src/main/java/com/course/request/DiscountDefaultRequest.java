package com.course.request;

import java.util.Date;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class DiscountDefaultRequest {	

    @NotNull(message = "Discount percent is required")
    @Min(value = 0, message = "Discount percent must be greater than or equal to 0")
    @Max(value = 70, message = "Giá giảm phải nhỏ hơn 70%")
    private Double discountPercent;

    @NotNull(message = "Account ID is required")
    private Integer accountId;

    private Boolean active;
    
    private Boolean defaultDiscount = true;
    
    @NotNull(message = "Course ID is required")
    private Integer courseId;
    
    @NotNull(message = "Start date is required")
    private Date startDate;

    @NotNull(message = "End date is required")
    private Date endDate;
}
