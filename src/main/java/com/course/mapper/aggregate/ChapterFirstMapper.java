package com.course.mapper.aggregate;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.Chapter;
import com.course.model.Lesson;
import com.course.request.ChapterFirstRequest;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ChapterFirstMapper {

    @Mapping(target = "title", source = "titleChapter")
    @Mapping(target = "course.id", source = "courseId")
    @Mapping(target = "active", constant = "true")
    Chapter toChapter(ChapterFirstRequest request);

    @Mapping(target = "title", source = "titleLesson")
    @Mapping(target = "active", constant = "true")
    Lesson toLesson(ChapterFirstRequest request);
}
