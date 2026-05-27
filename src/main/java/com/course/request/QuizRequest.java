package com.course.request;

import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuizRequest {

    private Integer id;

    @NotBlank(message = "Title không được bỏ trống")
    private String title;

    @NotNull(message = "CourseId không được bỏ trống")
    private Integer courseId;
    private String excelUrl;
    
    private List<QuestionRequest> questions;

    
}
