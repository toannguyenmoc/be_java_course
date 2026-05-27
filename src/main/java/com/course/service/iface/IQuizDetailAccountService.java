package com.course.service.iface;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.QuizDetailAccountRequest;
import com.course.response.QuizDetailAccountResponse;

public interface IQuizDetailAccountService {

    QuizDetailAccountResponse findById(Integer id);

    QuizDetailAccountResponse create(QuizDetailAccountRequest req);

    QuizDetailAccountResponse update(Integer id,QuizDetailAccountRequest req);

    QuizDetailAccountResponse delete(Integer id);

    PaginationResponse<QuizDetailAccountResponse> findAll(
            Pageable pageable,
            String answers,
            Boolean result,
            Integer questionId,
            Integer quizAccountId,
            Integer accountId
    );

    List<QuizDetailAccountResponse> createAll(List<QuizDetailAccountRequest> reqs);
    
}
