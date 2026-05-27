package com.course.response;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class LessonResponse {
	private Integer id;
	private String title;
	private String description;
	private Integer lessonOrder;
	private String presignedUrl;
	private Integer duration;
	private Boolean active;



	private Integer chapterId;
	private String chapterTitle;
	
	private Integer teacherId;
    private Integer courseId;
}
