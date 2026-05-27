package com.course.request;

import java.util.Date;

import lombok.Data;

@Data
public class AccountRequest {
	private String fullname;
	private Boolean gender;
	
	private Date birthday;
	private String phone;
	private String avatarUrl;
}
