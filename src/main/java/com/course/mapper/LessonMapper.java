package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.Lesson;
import com.course.request.LessonRequest;
import com.course.response.LessonResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface LessonMapper {

    @Mapping(source = "chapterId", target = "chapter.id")
    Lesson toEntity(LessonRequest dto); // videoKey không map từ request

    @Mapping(target = "chapterId", source = "chapter.id")
    @Mapping(target = "chapterTitle", source = "chapter.title")

    LessonResponse toResponse(Lesson entity);

    List<LessonResponse> toResponseList(List<Lesson> entities);
}
