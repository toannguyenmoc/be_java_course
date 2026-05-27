package com.course.request;

import lombok.Data;

@Data
public class BlockCourseRequest {

	private boolean active;
    private String rejectReason;
}
