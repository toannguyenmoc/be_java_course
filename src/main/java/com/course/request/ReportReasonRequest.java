package com.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

@Data
public class ReportReasonRequest {

    @NotBlank(message = "Lý do báo cáo không được để trống")
    @Size(max = 255, message = "Lý do báo cáo tối đa 255 ký tự")
    private String reason;

    private Boolean active;
}
