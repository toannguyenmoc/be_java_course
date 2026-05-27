package com.course.model;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import com.course.enums.RegistrationStatus;
import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name = "InstructorRegistrations")
public class InstructorRegistration {
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;

	@JsonIgnore
	@OneToOne
	@JoinColumn(name = "account_id", nullable = false)
	private Account account;

	@Column(columnDefinition = "varchar(20)")
	private String idCardNumber; // Số CCCD

	@Column(columnDefinition = "nvarchar(255)")
	private String address;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String fullname;

	@Column(columnDefinition = "varchar(15)")
	private String phone;
	
	private String dob;
	private String frontIdCardUrl;
	private String backIdCardUrl;

	// Trạng thái đơn
	@Enumerated(EnumType.STRING)
	private RegistrationStatus status;

	@Column(columnDefinition = "nvarchar(500)")
	private String rejectionReason;

	@CreationTimestamp
	private Date createdAt;

	@UpdateTimestamp
	private Date updatedAt;

	@OneToMany(mappedBy = "instructorRegistration", cascade = CascadeType.ALL, orphanRemoval = true)
	private List<RegistrationCertificate> certificates = new ArrayList<>();
	
}
