package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.course.model.Account;
import com.course.model.Quiz;
import com.course.model.QuizAccount;
import com.course.request.QuizAccountRequest;
import com.course.response.QuizAccountResponse;
import com.course.response.QuizDetailAccountResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuizAccountMapper {

    //QuizAccountRequest -> QuizAccount model
    @Mapping(source = "quizId", target = "quiz", qualifiedByName = "mapQuizAccount")
    @Mapping(source = "accountId", target = "account", qualifiedByName = "mapAccount")
    QuizAccount toEntity(QuizAccountRequest req);

    // Map quizId -> Quiz
    @Named("mapQuizAccount")
    default Quiz mapQuizAccount(Integer quizId) {
        if (quizId == null) return null;
        Quiz quiz = new Quiz();
        quiz.setId(quizId);
        return quiz;
    }

    // map accountId -> Account
    @Named("mapAccount")
    default Account mapAccount(Integer accountId) {
        if (accountId == null) return null;
        Account account = new Account();
        account.setId(accountId);
        return account;
    }

    //QuizAccount model -> QuizAccountResponse
    @Mapping(source = "quiz.id", target = "quizId")
    @Mapping(source = "account.id", target = "accountId")
    @Mapping(target = "quizDetailAccounts", expression = "java(getQuizDetailAccount(quizAccountModel))") // Đặt giá trị mặc định là null
    QuizAccountResponse toResponse(QuizAccount quizAccountModel);

    // Lấy QuizDetailAccountResponse từ QuizAccount model
    default List<QuizDetailAccountResponse> getQuizDetailAccount(QuizAccount quizAccountModel) {
        if (quizAccountModel == null || quizAccountModel.getQuizDetailAccounts() == null) {
            return null;
        }

        return quizAccountModel.getQuizDetailAccounts()
            .stream()
            .map(detail -> {
                QuizDetailAccountResponse res = new QuizDetailAccountResponse();
                res.setId(detail.getId());
                res.setQuestionId(detail.getQuestion().getId());
                res.setAnswers(detail.getAnswers());
                res.setResult(detail.isResult());
                res.setQuizAccountId(detail.getQuizAccount().getId());
                res.setQuestionTitle(detail.getQuestion().getTitle());
                // Thêm field nào bạn có!
                return res;
            })
            .toList();
    }


    //List QuizAccount -> List QuizAccountResponse
    List<QuizAccountResponse> toResponseList(List<QuizAccount> quizAccountModels);

    //List QuizAccountRequest -> List QuizAccount
    List<QuizAccount> toEntityList(List<QuizAccountRequest> requests);

}
