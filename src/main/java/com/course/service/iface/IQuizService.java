package com.course.service.iface;

import java.util.List;
import org.springframework.data.domain.Pageable;
import com.course.payload.PaginationResponse;
import com.course.request.CheckAnswerRequest;
import com.course.request.QuizRequest;
import com.course.response.QuizDetailAccountResponse;
import com.course.response.QuizInstructorResponse;
import com.course.response.QuizResponse;

public interface IQuizService {

    QuizResponse findById(Integer id);

    QuizResponse create(QuizRequest req);

    QuizResponse update(Integer id,QuizRequest req);

    QuizResponse delete(Integer id);

    PaginationResponse<QuizResponse> findAll(
            Pageable pageable,
            String title,
            Integer courseId,
            Integer accountId
    );

    List<QuizResponse> findByCourseId(Integer courseId);

    List<QuizDetailAccountResponse> checkAnswer(List<CheckAnswerRequest> request);

    List<QuizInstructorResponse> findByCourseIdForTeacher(Integer courseId);
}
