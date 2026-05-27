package com.course.model;

import java.util.Date;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name="CourseRegistrations")
public class CourseRegistration {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	private String orderCode;
	private double amount;
	private double fee;
	private double discount;
	private double commissionPercent;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String paymentMethod;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(updatable = false)
	private Date createdAt;
	
	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	private Date updatedAt;
	
	private int status;
	
	@ManyToOne
	@JoinColumn(name="accountId", nullable = false)
	private Account account;
	
	@ManyToOne
	@JoinColumn(name="courseId", nullable = false)
	private Course course;
	
	@OneToOne(mappedBy = "courseRegistration")
	private AccountCourseProgress accountCourseProgress;
	
	@OneToMany(mappedBy = "courseRegistration")
	private List<Certificate> certificates;
	
	@OneToMany(mappedBy = "courseRegistration")
	private List<Review> reviews;
	
	@OneToMany(mappedBy = "courseRegistration")
	private List<ReportCourse> reportCourses;

	////////////////////////////////////////////////
	@OneToMany(mappedBy = "courseRegistration")
	private List<TransactionLog> transactionLogs;
}
