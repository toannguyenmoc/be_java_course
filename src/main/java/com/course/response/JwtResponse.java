package com.course.response;

import lombok.Data;
import lombok.NoArgsConstructor;


@Data
@NoArgsConstructor
public class JwtResponse {
	private String token;
	private String type = "Bearer";
	private Integer id;
	private String username;
	private String email;
	private String roles;
	private String provider;
	private String avatar;
	
	public JwtResponse(String accessToken, Integer id, String username, String email, String roles, String provider, String avatar) {
		this.token = accessToken;
		this.id = id;
		this.username = username;
		this.email = email;
		this.roles = roles;
		this.provider = provider;
		this.avatar = avatar;
	}
}
