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
public class AccountResponse {
	private Integer id;
	private String email;
	private String fullname;
//	private String password;
	private String phone;
	private Boolean gender;
	private Date birthday;
	private String avatarUrl;
	private Boolean active;
	private String roleName;
}
