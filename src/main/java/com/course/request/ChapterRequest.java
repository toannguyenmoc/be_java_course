package com.course.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
public class ChapterRequest {
	
	@NotNull
	private Integer id;

    @NotBlank(message = "Chapter title must not be blank")
    @Size(max = 255, message = "Chapter title must not exceed 255 characters")
    private String title;

    @NotNull(message = "Thứ tự bài học không được bỏ trống")
    @Min(value = 1, message = "Thứ tự chương phải lớn hơn hoặc bằng 1")
    private Integer chapterOrder;

    private boolean active;

    @Min(value = 1, message = "Vui lòng chọn khoá học")
    private Integer courseId;

}
