package com.course.service.iface;

import java.util.List;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.AnswerRequest;
import com.course.response.AnswerResponse;

public interface IAnswerService {

    AnswerResponse findById(Integer id);

    AnswerResponse create(AnswerRequest req);

    AnswerResponse update(Integer id,AnswerRequest req);

    AnswerResponse delete(Integer id);

    PaginationResponse<AnswerResponse> findAll(
            Pageable pageable,
            String title,
            Boolean correct,
            Integer questionId,
            Integer accountId
    );

    List<AnswerResponse> findByQuestionId(Integer questionId);
}
