package com.course.mapper;

import java.util.List;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.course.model.Answer;
import com.course.model.Question;
import com.course.model.Quiz;
import com.course.request.QuestionRequest;
import com.course.response.AnswerResponse;
import com.course.response.QuestionResponse;
import com.course.service.iface.IAnswerService;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuestionMapper {

    // Question Request -> Question model
    @Mapping(source = "quizId", target = "quiz", qualifiedByName = "mapQuiz")

    Question toEntity(QuestionRequest req);

    //Map quiz model
    @Named("mapQuiz")
    default Quiz mapParent(Integer quizId) {
        if (quizId == null) return null;
        Quiz quiz = new Quiz();
        quiz.setId(quizId);
        return quiz;
    }

    //Question Model -> Question Response
    @Mapping(source = "quiz.id", target = "quizId")
    @Mapping(target = "answers", expression = "java(answerService.findByQuestionId(questionModel.getId()))")
    @Mapping(target = "checkbox", expression = "java(mapCheckbox(questionModel))")
    QuestionResponse toResponse(Question questionModel, @Context IAnswerService answerService);

    default Boolean mapCheckbox(Question questionModel) {
        if (questionModel.getAnswers() == null) return null;

        List<Answer> list = questionModel.getAnswers();
        if (list == null || list.isEmpty()) return false;

        long totalAnswerCorrect = list.stream()
                .filter(Answer::isCorrect)
                .count();

        return totalAnswerCorrect > 1; // checkbox khi có nhiều đáp án đúng
    }


    //List question model -> list question response
    List<QuestionResponse> toResponseList(List<Question> questionModels, @Context IAnswerService answerService);

    //List question request  -> list question model
    List<Question> toEntityList(List<QuestionRequest> questionRequests);

}

