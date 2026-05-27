package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.course.model.Question;
import com.course.model.QuizAccount;
import com.course.model.QuizDetailAccount;
import com.course.request.QuizDetailAccountRequest;
import com.course.response.QuizDetailAccountResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuizDetailAccountMapper {
    
    // QuizDetailAccount Request -> QuizDetailAccount model
    @Mapping(source = "questionId", target = "question", qualifiedByName = "mapQuestion")
    @Mapping(source = "quizAccountId", target = "quizAccount", qualifiedByName = "mapQuizAccount")
    QuizDetailAccount toEntity(QuizDetailAccountRequest req);

    // Map questionId -> Question
    @Named("mapQuestion")
    default Question mapQuestion(Integer questionId) {
        if (questionId == null) return null;
        Question question = new Question();
        question.setId(questionId);
        return question;
    }

    // Map quizAccountId -> QuizAccount
    @Named("mapQuizAccount")
    default QuizAccount mapQuizAccount(Integer quizAccountId) {
        if (quizAccountId == null) return null;
        QuizAccount quizAccount = new QuizAccount();
        quizAccount.setId(quizAccountId);
        return quizAccount;
    }

    // QuizDetailAccount model -> QuizDetailAccountResponse
    @Mapping(source = "question.id", target = "questionId")
    @Mapping(source = "quizAccount.id", target = "quizAccountId")
    @Mapping(source = "question.title", target = "questionTitle")
    QuizDetailAccountResponse toResponse(QuizDetailAccount quizDetailAccountModel);

    // List QuizDetailAccount -> List QuizDetailAccountResponse
    List<QuizDetailAccountResponse> toResponseList(List<QuizDetailAccount> quizDetailAccountModels);

    // List QuizDetailAccountRequest -> List QuizDetailAccount
    List<QuizDetailAccount> toEntityList(List<QuizDetailAccountRequest> requests);
    
}
