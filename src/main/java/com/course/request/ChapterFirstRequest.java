package com.course.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ChapterFirstRequest {
	
	@NotNull(message = "courseId không được để trống")
	@Min(value = 1, message = "Vui lòng chọn khoá học")
    private Integer courseId;
    
    // Mã định danh tạm do FE sinh ra (uuidv4) dùng để gom nhóm 
    private String formId;
    
    @NotBlank(message = "Tiêu đề chương không được để trống")
    @Size(min = 5, max = 255, message = "Độ dài tên phải từ 5 đến 255 ký tự")
    private String titleChapter;

    private Integer chapterOrder;

	@NotBlank(message = "Tiêu đề video không được để trống")
	@Size(min = 5, max = 255, message = "Độ dài tên phải từ 5 đến 255 ký tự")
	private String titleLesson;

	@NotBlank(message = "Mô tả không được để trống")
	private String description;

	private Integer lessonOrder;

	@Min(value = 1, message = "Thời lượng phải lớn hơn 0")
	private int duration;
	
	@NotBlank(message = "Video không được để trống")
	private String videoKey;
}
