package com.course.request;

import jakarta.validation.constraints.*;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ReportCourseRequest {

    @NotBlank(message = "Mô tả không được để trống")
    @Size(min = 10, max = 1000, message = "Mô tả phải từ 10 đến 1000 ký tự")
    private String description;

    @NotNull(message = "Trạng thái không được để trống")
    @Min(value = 0, message = "Trạng thái không hợp lệ")
    @Max(value = 3, message = "Trạng thái không hợp lệ") 
    // 0 = pending, 1 = approved, 2 = rejected, 3 = resolved
    private Integer status;

    @NotNull(message = "Lý do báo cáo không được để trống")
    private Integer reportReasonId;

    @NotNull(message = "Khoá học bị báo cáo không được để trống")
    private Integer courseRegistrationId;
}
