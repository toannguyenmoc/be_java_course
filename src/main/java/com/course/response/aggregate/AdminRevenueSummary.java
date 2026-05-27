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
@Subselect("SELECT * FROM vw_AdminRevenueSummary")
@Synchronize({"courses", "accounts", "categories", "course_registrations"})
@Data
public class AdminRevenueSummary {

    @Id
    private Integer id;                

    private String courseTitle;               
    private String categoryName;              
    private String teacherName;               
    private Date courseCreatedDate;           

    private Integer transactionYear;          
    private Integer transactionMonth;         

    private Integer totalTransactions;        
    private Double totalAmount;              
    private Double totalDiscountAmount;       
    private Double totalStudentPaid;          
    private Double totalAdminEarned;          
    private Double totalTeacherEarned;               
    private Double commissionPercent;   
    
    private Double discount;
    private Integer teacherId;
}
