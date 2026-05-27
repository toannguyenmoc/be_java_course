package com.course.request;

import java.util.List;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class DiscountRequest {

    @NotBlank(message = "Title must not be blank")
    @Size(max = 255, message = "Title must be at most 255 characters")
    private String title;
    
    @NotBlank(message = "Discount code must not be blank")
    @Size(max = 255, message = "Discount code must be at most 255 characters")
	private String discountCode;

    @NotBlank(message = "Description must not be blank")
    @Size(max = 255, message = "Description must be at most 255 characters")
    private String description;

    @NotNull(message = "Discount percent is required")
    @Min(value = 0, message = "Discount percent must be greater than or equal to 0")
    @Max(value = 1000000000, message = "Discount must be less than or equal to 100,000,000")
    private Double discountPercent;

    @NotNull(message = "Account ID is required")
    private Integer accountId;

    private Boolean active;
    
    private Boolean defaultDiscount = false;
    
    @NotNull(message = "Discount courses must not be null")
    @Size(min = 1, message = "At least one course must be included")
    private List<DiscountCourseRequest> discountCourses;
}
