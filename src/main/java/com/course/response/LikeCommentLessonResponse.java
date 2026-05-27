package com.course.response;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LikeCommentLessonResponse {
    
    
	private Integer id;

	private boolean status;
	
	private Integer accountId;
	
	private Integer commentLessonId;

}
