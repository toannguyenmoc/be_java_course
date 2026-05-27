package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.course.model.Answer;
import com.course.model.Question;
import com.course.request.AnswerRequest;
import com.course.response.AnswerResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AnswerMapper {

    // AnswerRequest -> Answer model
    @Mapping(source = "questionId", target = "question", qualifiedByName = "mapQuestion")
    Answer toEntity(AnswerRequest req);

    //Map question
    @Named("mapQuestion")
    default Question mapQuestion(Integer questionId){
        if(questionId == null){
            return null;
        }
        Question questionModel = new Question();
        questionModel.setId(questionId);
        return questionModel;
    }

    // Answer model -> Answer Response
    @Mapping(source = "question.id", target = "questionId")
    AnswerResponse toResponse(Answer answerModel);

    //List Answer model -> List Answer Response
    List<AnswerResponse> toResponseList(List<Answer> answerModels);

    //List Answer Request -> List Answer model
    List<Answer> toEntityList(List<AnswerRequest> requests);


}
