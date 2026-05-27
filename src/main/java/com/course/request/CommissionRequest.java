package com.course.request;

import java.util.Date;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class CommissionRequest {
	
	@NotNull(message = "Phần trăm không được để trống")
	@Min(value = 0,message = "Phần trăm phải lớn hơn không")
	@Max(value = 100,message = "Phần trăm phải nhỏ hơn 100")
	private double commissionPercent;
	
	private Date applicableDate;
	
	@NotNull(message = "accountId không được để trống")
    private Integer accountId;
	
}
