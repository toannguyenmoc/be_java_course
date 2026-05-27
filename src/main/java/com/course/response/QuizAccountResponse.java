package com.course.response;

import java.util.Date;
import java.util.List;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@NoArgsConstructor
@AllArgsConstructor
@Data
@Builder
public class QuizAccountResponse {
    private Integer id;
    private int totalCorrect;
    private int totalWrong;
    private boolean completed;
    private Integer quizId;
    private Integer accountId;

	private Date createdAt;
	private Date updatedAt;

    private List<QuizDetailAccountResponse> quizDetailAccounts;
}
