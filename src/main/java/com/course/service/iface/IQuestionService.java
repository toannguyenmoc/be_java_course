package com.course.service.iface;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.QuestionRequest;
import com.course.response.QuestionResponse;

public interface IQuestionService {

    QuestionResponse findById(Integer id);

    QuestionResponse create(QuestionRequest req);

    QuestionResponse update(Integer id,QuestionRequest req);

    QuestionResponse delete(Integer id);

    PaginationResponse<QuestionResponse> findAll(
            Pageable pageable,
            String keyword,
            String title,
            String content,
            Boolean status,
            Integer quizId,
            Integer accountId
    );

    List<QuestionResponse> findByQuizId(Integer quizId);
}
