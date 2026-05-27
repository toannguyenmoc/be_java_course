package com.course.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class QuizDetailAccountResponse {
    
    private Integer id;
    private String answers;
    private boolean result;
    private Integer questionId;
    private Integer quizAccountId;
    private String questionTitle;

}
