package com.course.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class LessonRequest {

	@NotBlank(message = "Tiêu đề video không được để trống")
	private String title;

	@NotBlank(message = "Mô tả không được để trống")
	private String description;

	@NotNull(message = "Thứ tự video không được để trống")
	@Min(value = 1, message = "Thứ tự video phải >= 1")
	private Integer lessonOrder;

	private Boolean active;
	
	@NotNull(message = "Vui lòng chọn chương")
	@Min(value = 1, message = "Vui lòng chọn chương")
	private Integer chapterId;

	private String formId;

	@Min(value = 1, message = "Thời lượng không được để trống")
	private int duration;


	private String videoKey;
}
