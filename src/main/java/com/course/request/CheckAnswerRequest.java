package com.course.request;

import java.util.List;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class CheckAnswerRequest {
    private Integer questionId;
    private Integer quizAccountId;
    private List<Map<String, Object>> answers;
}
