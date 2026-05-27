package com.course.request;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class QuizAccountRequest {

    // @Min(value = 0, message = "totalCorrect ít nhất bằng 0")
    // private int totalCorrect;
    
    // @Min(value = 0, message = "totalWrong ít nhất bằng 0")
    // private int totalWrong;
    
    // private boolean completed;
    
    @NotNull(message = "quizId không được để trống")
    private Integer quizId;
    
    @NotNull(message = "accountId không được để trống")
    private Integer accountId;

}
