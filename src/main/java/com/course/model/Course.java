package com.course.model;

import java.util.Date;
import java.util.List;

import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.course.enums.CourseApprovalStatus;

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
import jakarta.persistence.Transient;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name="Courses")
public class Course {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String title;
	
	@Column(columnDefinition = "varchar(255)", unique = true)
	private String slug;
	
	@Column(columnDefinition = "nvarchar(max)")
	private String imageUrl;
	
	@Column(columnDefinition = "nvarchar(max)")
	private String description;
	
	@Column(columnDefinition = "nvarchar(max)")
	private String shortDescription;
	
	private double price;
	
	//=================================================

	//ngay được duyệt
	@Temporal(TemporalType.TIMESTAMP)
	private Date approvedAt;

	//trạng thái duyệt khóa học
	private int approvalStatus;
	@Column(columnDefinition = "nvarchar(max)")
	//lý do từ chối
	private String rejectReason;

	@Transient
	public CourseApprovalStatus getCourseApprovalStatus() {
	    return CourseApprovalStatus.fromCode(this.approvalStatus);
	}

	public void setCourseApprovalStatus(CourseApprovalStatus approvalStatus) {
	    this.approvalStatus = approvalStatus.getStatus();
	}
	
	//==================================================

	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(updatable = false)
	private Date createdAt;

	@UpdateTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	private Date updatedAt;

	private boolean active;
	
	private boolean deleted;
	
	@ManyToOne
	@JoinColumn(name="accountId", nullable = false)
	private Account account;
	
	@ManyToOne
	@JoinColumn(name="categoryId", nullable = false)
	private Category category;
	
	@OneToMany(mappedBy = "course")
	private List<CourseRegistration> courseRegistrations;
	
	@OneToMany(mappedBy = "course", fetch = FetchType.EAGER)
	private List<Chapter> chapters;
	
	@OneToMany(mappedBy = "course")
	private List<Quiz> quizes;
	
	@OneToMany(mappedBy = "course")
	private List<DiscountCourse> discountCourses;
}
