package com.course.response;

import java.sql.Date;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CourseRegistrationResponse {
    private Integer id;
    private String orderCode;
    private double amount;
    private double fee;
    private double discount;
    private double commissionPercent;
    private String paymentMethod;
    private Date createdAt;
    private Date updatedAt;
    private int status;
    private Integer accountId;
    private Integer currentLessonId;
    private CourseResponse course;
    
    private String studentName;

}
