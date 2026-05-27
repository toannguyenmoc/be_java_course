package com.course.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuizDetailAccountRequest {
    
    Integer id;

    @NotBlank(message = "Answer không được để trống")
    private String answers;

    private boolean result;

    @NotNull(message = "questionId không được để trống")
    private Integer questionId;

    @NotNull(message = "quizAccountId không được để trống")
    private Integer quizAccountId;

}
