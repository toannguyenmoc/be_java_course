package com.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class AnswerRequest {

    private Integer id;

    @NotBlank(message = "Title không được để trống")
    private String title;

    @NotNull(message = "Correct không được để trống")
	private Boolean correct;
    
    // @NotNull(message = "QuestionId không được để trống")
    private Integer questionId;
}
