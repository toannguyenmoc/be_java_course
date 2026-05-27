package com.course.response;

import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class QuizResponse {
    private Integer id;
    private String title;
    private Integer courseId;
    private Integer totalQuestion;
    private Integer totalQuizAccount;
    private List<QuestionResponse> questions;
}
