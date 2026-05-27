package com.course.model;

import java.util.Date;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import jakarta.persistence.Temporal;
import jakarta.persistence.TemporalType;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name="Accounts")
public class Account {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(columnDefinition = "varchar(255)", unique = true)
	private String email;
	
	@Column(columnDefinition = "varchar(255)")
	private String password;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String fullname;
	
	private Boolean gender;
	
	@Temporal(TemporalType.DATE)
	private Date birthday;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String avatarUrl;
	
	private double blance;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(updatable = false)
	private Date createdAt;
	
	private boolean active;
	private String provider;
	
	@ManyToOne(fetch = FetchType.EAGER)
	@JoinColumn(name="roleId", nullable = false)
	private Role role;
	
	@OneToMany(mappedBy = "account")
	private List<InstructorRegistration> instructorRegistrations;
	
	@OneToMany(mappedBy = "account")
	private List<TransactionLog> transactionLogs;
	
	@OneToMany(mappedBy = "account")
	private List<Course> courses;
	
	@OneToMany(mappedBy = "account")
	private List<Commission> commissions;
	
	@OneToMany(mappedBy = "account")
	private List<CourseRegistration> courseRegistrations;
	
	@OneToMany(mappedBy = "account")
	private List<ProgressVideo> progressVideos;
	
	@OneToMany(mappedBy = "account")
	private List<CommentLesson> commentLessons;
	
	@OneToMany(mappedBy = "account")
	private List<LikeCommentLesson> likeCommentLessons;
	
	@OneToMany(mappedBy = "account")
	private List<QuizAccount> quizAccounts;
	
	@OneToMany(mappedBy = "account")
	private List<Discount> discounts;
	
	@OneToMany(mappedBy = "account")
	private List<AccountBank> accountBanks;
}

