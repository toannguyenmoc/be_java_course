package com.course.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Builder
public class AccountCourseProgressResponse {

    private Integer id;
	private int totalVideoCourse;
	private int totalVideoCompleted;
	private Date updatedAt;
    private Integer courseRegistrationId;


}
