package com.course.response.aggregate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import lombok.Data;

import java.util.Date;

@Entity
@Immutable
@Subselect("SELECT * FROM vw_AdminCourseSummary")
@Synchronize({"courses", "course_registrations", "account_course_progress", "accounts", "categories"})
@Data
public class AdminCourseSummary {

    @Id
    private Integer courseId;

    private String courseTitle;
    private String categoryName;
    private String createdBy;
    private Date createdDate;
    private Boolean courseStatus;

    private Integer totalEnrollments;
    private Integer completed;
    private Integer inProgress;
    private Integer notStarted;
    private Double completionRate;
    
    private Integer teacherId;
}
