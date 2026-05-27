package com.course.mapper;

import java.util.List;

import org.mapstruct.Context;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;

import com.course.model.Course;
import com.course.model.Quiz;
import com.course.request.QuizRequest;
import com.course.response.QuizResponse;
import com.course.service.iface.IQuestionService;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface QuizMapper {

    //QuizRequest → Quiz Entity
    @Mapping(source = "courseId", target = "course", qualifiedByName = "mapCourse")
    Quiz toEntity(QuizRequest req);

    // Helper method map courseId → Course object
    @Named("mapCourse")
    default Course mapCourse(Integer courseId) {
        if (courseId == null) return null;
        Course course = new Course();
        course.setId(courseId);
        return course;
    }

    // Quiz Entity → QuizResponse
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(target = "totalQuestion", expression = "java(quizModel.getQuestions() != null ? quizModel.getQuestions().size() : 0)")
    @Mapping(target = "totalQuizAccount", expression = "java(quizModel.getQuizAccounts() != null ? quizModel.getQuizAccounts().size() : 0)")
    @Mapping(target = "questions", expression = "java(iQuestionService.findByQuizId(quizModel.getId()))")
    QuizResponse toResponse(Quiz quizModel, @Context IQuestionService iQuestionService);

    // Danh sách
    List<QuizResponse> toResponseList(List<Quiz> quizModels, @Context IQuestionService iQuestionService);

    List<Quiz> toEntityList(List<QuizRequest> quizRequests);
}
