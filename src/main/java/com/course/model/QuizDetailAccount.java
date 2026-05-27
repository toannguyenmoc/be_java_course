package com.course.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Entity
@Table(name="QuizDetailAccounts")
public class QuizDetailAccount {

	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Integer id;
	
	@Column(columnDefinition = "nvarchar(max)")
	private String answers;
	
	private boolean result;
	
	@ManyToOne
	@JoinColumn(name="questionId", nullable = false)
	private Question question;
	
	@ManyToOne
	@JoinColumn(name="quizAccountId", nullable = false)
	private QuizAccount quizAccount;
}
