package com.course.request;


import java.util.List;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuestionRequest {

    Integer id;

    @NotBlank(message = "title không được để trống!")
    private String title;

    private boolean status;
    
    @NotNull(message = "quizId không được để trống")
    private Integer quizId;
    
    private List<AnswerRequest> answers;
}
