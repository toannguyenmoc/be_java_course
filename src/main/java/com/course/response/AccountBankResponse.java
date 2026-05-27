package com.course.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountBankResponse {
	
	private Integer id;
	private String bankCode;
	private String bankName;
	private String accountNumber;
	private String accountHolder;
	private Date accountOpenedAt;
	
	private Date createAt;

	private Boolean defaultBank;

	private Integer accountId;
}
