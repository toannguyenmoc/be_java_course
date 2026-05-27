package com.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CategoryRequest {

	@NotBlank(message = "Tiêu đề không được để trống")
    @Size(min = 5, max = 255, message = "Độ dài tên phải từ 5 đến 255 ký tự")
	private String name;
	
	@NotBlank(message = "Đường dẫn không được để trống")
	private String slug;
}
