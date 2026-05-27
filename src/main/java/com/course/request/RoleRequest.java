package com.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class RoleRequest {
	@NotBlank(message = "Tên không được để trống")
    @Size(min = 5, max = 255, message = "Độ dài tên phải từ {min} đến {max} ký tự")
	private String roleName;
}
