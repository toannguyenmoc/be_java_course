package com.course.response;

import java.util.ArrayList;
import java.util.List;


import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor

public class QuestionInstructorResponse {
    private Integer id;
	private String title;
	private boolean status;
	private Integer quizId;
	private List<AnswerInstructorResponse> answers  = new ArrayList<>();
}
