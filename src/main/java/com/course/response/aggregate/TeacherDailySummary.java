package com.course.response.aggregate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import lombok.Data;

@Entity
@Immutable
@Subselect("SELECT * FROM vw_DailyTeacherSummary")
@Synchronize({"courses", "accounts", "course_registrations"})
@Data
public class TeacherDailySummary {

    @Id
    private Integer summaryId;  

    private String summaryDate;  
    private Integer teacherId;   

    private Integer totalTransactions;  
    private Double totalAmount;         
    private Double totalDiscountAmount; 
    private Double totalStudentPaid;    
    private Double totalTeacherEarned;  

    private Integer newCoursesCreated;  
    private Integer newEnrollments;     
}
