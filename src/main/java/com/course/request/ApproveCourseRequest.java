package com.course.request;

import java.util.Date;

import lombok.Data;

@Data
public class ApproveCourseRequest {

	private int approvalStatus;
    private String rejectReason;
    private Date approvedAt;
}
