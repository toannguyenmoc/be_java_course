package com.course.request;

import java.util.Date;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AccountBankRequest {

	@NotBlank(message = "Tên bank không được để trống")
	private String bankCode;
	
	@NotBlank(message = "Tên bank không được để trống")
	private String bankName;
	
	@NotBlank(message = "Số tài khoản không được để trống")
	private String accountNumber;
	
	@NotBlank(message = "Tên người sở hữu không được để trống")
	private String accountHolder;
	
	private Boolean defaultBank;
	
	@NotNull(message = "accountId không được để trống")
	private Integer accountId;
}
