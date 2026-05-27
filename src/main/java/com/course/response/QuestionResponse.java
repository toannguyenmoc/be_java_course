package com.course.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class QuestionResponse {
    private Integer id;
    private String title;
    private boolean status;
    private Integer quizId;
    private Boolean checkbox;
    private List<AnswerResponse> answers;
}
