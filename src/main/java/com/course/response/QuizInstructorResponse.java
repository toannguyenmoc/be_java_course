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
public class QuizInstructorResponse {
    private Integer id;
	
	private String title;
	private Integer courseId;
	private List<QuestionInstructorResponse> questions;
}
