package com.course.mapper.aggregate;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.Chapter;
import com.course.model.Course;
import com.course.model.Lesson;
import com.course.request.CourseFirstRequest;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CourseFirstMapper {

    @Mapping(target = "title", source = "titleCourse")
    @Mapping(target = "description", source = "descriptionCourse")
    @Mapping(target = "account.id", source = "accountId")
    @Mapping(target = "category.id", source = "categoryId")
    @Mapping(target = "active", constant = "true")
    Course toCourse(CourseFirstRequest request);

    @Mapping(target = "title", source = "titleChapter")
    @Mapping(target = "active", constant = "true")
    Chapter toChapter(CourseFirstRequest request);

    @Mapping(target = "title", source = "titleLesson")
    @Mapping(target = "description", source = "descriptionLesson")
    @Mapping(target = "active", constant = "true")
    Lesson toLesson(CourseFirstRequest request);
}

