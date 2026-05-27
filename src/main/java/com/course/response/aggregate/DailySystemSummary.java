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
@Subselect("SELECT * FROM vw_DailySystemSummary")
@Synchronize({
    "transaction_logs",
    "accounts",
    "courses",
    "course_registrations"
})
@Data
public class DailySystemSummary {

    @Id
    private Integer id;   

    private Date activityDate;

    private Integer totalTransactions;
    private Double totalAmount;
    private Double totalDiscountAmount;
    private Double totalStudentPaid;
    private Double totalAdminEarned;
    private Double totalTeacherEarned;

    private Integer totalAccountsRegistered;
    private Integer newTeachersRegistered;
    private Integer newStudentsRegistered;

    private Integer newCoursesCreated;
    private Integer newEnrollments;
}
