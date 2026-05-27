package com.course.request;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class LikeCommentLessonRequest {

	private Integer id;


	private boolean status;
	
    @NotNull(message = "AccountId không được để trống")
	private Integer accountId;
	@NotNull(message = "CommentLessonId không được để trống")
	private Integer commentLessonId;

}
