package com.course.service.iface;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.QuizAccountRequest;
import com.course.response.QuizAccountResponse;

public interface IQuizAccountService {

    QuizAccountResponse findById(Integer id);

    QuizAccountResponse create(QuizAccountRequest req);

    QuizAccountResponse update(Integer id,QuizAccountRequest req);

    QuizAccountResponse delete(Integer id);

    PaginationResponse<QuizAccountResponse> findAll(
            Pageable pageable,
            Integer totalCorrect,
            Integer totalWrong,
            Boolean completed,
            Integer quizId,
            Integer teacherAccountId,
            Integer studentAccountId
    );
    
}
