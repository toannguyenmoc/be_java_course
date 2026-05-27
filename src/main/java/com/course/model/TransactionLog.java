package com.course.model;

import java.util.Date;

import org.hibernate.annotations.CreationTimestamp;
import com.course.enums.TransactionLogStatus;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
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
@Table(name="TransactionLogs")
public class TransactionLog {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(columnDefinition = "varchar(100)")
	private String transactionCode;
	
	private double amount;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String accountHolder;
	
	@Column(columnDefinition = "varchar(20)")
	private String accountBankNumber;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String bankName;
	
	@Column(columnDefinition = "varchar(100)")
	private String bankTransactionCode;
	
	@Column(columnDefinition = "nvarchar(max)")
	private String description;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(updatable = false)
	private Date createdAt;
	
	@Temporal(TemporalType.TIMESTAMP)
	private Date approvedAt;
	
	private int status;
	
	@Transient
	public TransactionLogStatus getTransactionStatus() {
	    return TransactionLogStatus.fromStatus(this.status);
	}

	public void setTransactionStatus(TransactionLogStatus transactionStatus) {
	    this.status = transactionStatus.getStatus();
	}

	@ManyToOne
	@JoinColumn(name="accountId", nullable = false)
	private Account account;

	//////////////////////////////////////////////////////
	@ManyToOne
	@JoinColumn(name = "courseRegistrationId", nullable = true)
	private CourseRegistration courseRegistration;
}
