package com.course.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class AnswerInstructorResponse {
    	
	private Integer id;
	private String title;
	private boolean correct;
	private Integer questionId ;
    
}
