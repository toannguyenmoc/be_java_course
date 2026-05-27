package com.course.response;

import java.util.Date;

import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
public class ReportCourseResponse {
	
    private Integer id;
    private String description;
    private int status;
    private Date createdAt;
    private Date updatedAt;

    private Integer reportReasonId;
    private String reason;

    private Integer accountId;
    private String fullname;
    private String email;

    private Integer courseId;
    private String courseTitle;

//    private List<ReportImageResponse> reportImages;
}
