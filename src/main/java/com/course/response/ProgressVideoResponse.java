package com.course.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;

@Data
@Builder
@AllArgsConstructor
public class ProgressVideoResponse {
	
    private Integer id;
    private Date startedAt;
    private int watchedDuration;
    private Date completedAt;
    private boolean status;

    private Integer accountId;
    
    private Integer lessonId;
    private String lessonTitle;
}
