package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.Question;
import com.course.model.Quiz;
import com.course.response.AnswerInstructorResponse;
import com.course.response.QuestionInstructorResponse;
import com.course.response.QuizInstructorResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuizInstructorMapper {
    
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(target = "questions", expression = "java(mapQuestions(quiz))") // Set questions to null or handle as needed
    QuizInstructorResponse toResponse(Quiz quiz);

    default List<QuestionInstructorResponse> mapQuestions(Quiz quiz) {
        List<Question> questions = quiz.getQuestions();
        if (questions == null) {
            return null;
        }
        List<QuestionInstructorResponse> questionResponses = questions.stream()
                .map(question -> {
                    QuestionInstructorResponse questionResponse = new QuestionInstructorResponse();
                    questionResponse.setId(question.getId());
                    questionResponse.setTitle(question.getTitle());
                    questionResponse.setStatus(question.isStatus());
                    questionResponse.setQuizId(quiz.getId());
                    // You can map answers here if needed
                    questionResponse.setAnswers(
                        question.getAnswers().stream()
                            .map(answer -> {
                                AnswerInstructorResponse answerResponse = new AnswerInstructorResponse();
                                answerResponse.setId(answer.getId());
                                answerResponse.setTitle(answer.getTitle());
                                answerResponse.setCorrect(answer.isCorrect());
                                answerResponse.setQuestionId(question.getId());
                                return answerResponse;
                            }).toList()
                    );
                    return questionResponse;
                })
                .toList();
        return questionResponses;
    }


    List<QuizInstructorResponse> toResponseList(List<Quiz> quizzes);
}
