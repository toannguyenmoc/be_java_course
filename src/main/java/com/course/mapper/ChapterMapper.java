package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.Chapter;
import com.course.request.ChapterRequest;
import com.course.response.ChapterResponse;

@Mapper(componentModel = "spring", 
		unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ChapterMapper {

    // ChapterRequest -> Chapter (Entity)
    @Mapping(source = "courseId", target = "course.id")
    Chapter toEntity(ChapterRequest dto);

    // Chapter -> ChapterResponse (Response DTO)
    @Mapping(source = "course.account.id", target = "accountId")
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(source = "course.title", target = "titleCourse")
    @Mapping(target = "totalLessons", expression = "java(countActiveLessons(chapter))")
    ChapterResponse toResponse(Chapter chapter);

    // List mapping
    List<ChapterResponse> toResponseList(List<Chapter> chapters);

    List<Chapter> toEntityList(List<ChapterRequest> requests);
    
    default int countActiveLessons(Chapter chapter) {
        if (chapter == null || chapter.getLessons() == null) {
            return 0;
        }

        return (int) chapter.getLessons()
                      .stream()
                      .filter(l -> Boolean.TRUE.equals(l.isActive()))
                      .count();
    }
    
}
