package com.course.request;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class CourseFirstRequest {

	@NotBlank(message = "Tiêu đề không được để trống")
    @Size(max = 255, message = "Độ dài tên phải ít hơn 255 ký tự")
	private String titleCourse;
	
	@NotBlank(message = "Hình không được để trống")
	private String imageUrl;
	
	@NotBlank(message = "Mô tả khoá học không được để trống")
	private String descriptionCourse;
	
	@NotBlank(message = "Mô tả ngắn không được để trống")
	@Size(max = 60, message = "Độ dài tên phải ít hơn 60 ký tự")
	private String shortDescription;
	
	@NotNull(message = "Giá không được để trống")
    @Min(value = 0, message = "Giá phải >= 0")
	@Max(value = 1000000000, message = "Giá phải <= 1.000.000.000")
	private double price;
	
	@NotNull(message = "accountId không được để trống")
    private Integer accountId;
    
    @NotNull(message = "categoryId không được để trống")
    @Min(value = 1, message = "Vui lòng chọn loại khoá học")
    private Integer categoryId;
    
    // Mã định danh tạm do FE sinh ra (uuidv4) dùng để gom nhóm ảnh
    private String formId;
    
    @NotBlank(message = "Tiêu đề chương không được để trống")
    @Size(max = 255, message = "Độ dài tên phải ít hơn 255 ký tự")
    private String titleChapter;

    private Integer chapterOrder = 1;

	@NotBlank(message = "Tiêu đề video không được để trống")
	@Size(max = 255, message = "Độ dài tên phải ít hơn 255 ký tự")
	private String titleLesson;

	@NotBlank(message = "Mô tả không được để trống")
	private String descriptionLesson;

	private Integer lessonOrder = 1;

	@Min(value = 1, message = "Thời lượng phải lớn hơn 0")
	private int duration;
	
	@NotBlank(message = "Video không được để trống")
	private String videoKey;
}
