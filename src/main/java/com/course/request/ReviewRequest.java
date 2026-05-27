package com.course.request;

import jakarta.validation.constraints.*;
import lombok.Data;

@Data
public class ReviewRequest {

    @NotBlank(message = "Nội dung không được để trống")
    @Size(max = 2000, message = "Nội dung không được vượt quá {max} ký tự")
    private String content;

    @Min(value = 1, message = "Đánh giá phải >= 1")
    @Max(value = 5, message = "Đánh giá phải <= 5")
    private int rating;

    private Integer parentId; 

    @NotNull(message = "courseRegistration không được để trống")
    private Integer courseRegistrationId;
}
