package com.course.response;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QuizClientResponse {
    private Integer id;
    private String title;
    private Integer courseId;
    private Integer totalQuestion;
    private Integer totalQuizAccount;
}
