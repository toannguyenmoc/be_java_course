package com.course.model;

import java.util.Date;

import org.hibernate.annotations.CreationTimestamp;

import com.fasterxml.jackson.annotation.JsonFormat;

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
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@AllArgsConstructor
@NoArgsConstructor
@Data
@Entity
@Table(name="AccountBanks")
public class AccountBank {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(columnDefinition = "nvarchar(11)")
	private String bankCode;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String bankName;
	
	@Column(columnDefinition = "varchar(34)")
	private String accountNumber;
	
	@Column(columnDefinition = "nvarchar(255)")
	private String accountHolder;
	
	@CreationTimestamp
	@Temporal(TemporalType.TIMESTAMP)
	@Column(updatable = false)
	private Date createdAt;
	
	private Boolean defaultBank;
	
	@ManyToOne
	@JoinColumn(name="accountId", nullable = false)
	private Account account;
}
