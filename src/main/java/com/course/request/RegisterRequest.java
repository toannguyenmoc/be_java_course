package com.course.request;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {
	@NotBlank(message = "fullname requried!")
    private String fullname;
	
	@Email
	@NotBlank(message = "email requried!")
    private String email;
	
    @NotBlank(message = "password requried!")
	private String password;
    
    @NotNull(message = "role not null")
    private Integer roleId;
}
