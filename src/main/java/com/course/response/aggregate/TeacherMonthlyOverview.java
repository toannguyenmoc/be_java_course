package com.course.response.aggregate;

import jakarta.persistence.Entity;
import jakarta.persistence.Id;

import org.hibernate.annotations.Immutable;
import org.hibernate.annotations.Subselect;
import org.hibernate.annotations.Synchronize;

import lombok.Data;

@Entity
@Immutable
@Subselect("SELECT * FROM vw_TeacherMonthlyOverview")
@Synchronize({"courses", "accounts", "course_registrations"})
@Data
public class TeacherMonthlyOverview {

    @Id
    private Integer id;

    private Integer teacherId;              

    private Integer reportYear;         
    private Integer reportMonth;        

    private Integer totalTransactions;  
    private Double totalAmount;         
    private Double totalDiscountAmount; 
    private Double totalStudentPaid;    
    private Double totalAdminEarned;    
    private Double totalTeacherEarned;  

    private Integer newCoursesCreated;  
    private Integer newEnrollments;     
}
