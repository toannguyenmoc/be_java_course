package com.course.mapper;

import java.util.List;

import org.mapstruct.*;
import com.course.model.ProgressVideo;
import com.course.request.ProgressVideoRequest;
import com.course.response.ProgressVideoResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ProgressVideoMapper {

    // Request -> Entity
    @Mapping(source = "accountId", target = "account.id")
    @Mapping(source = "lessonId", target = "lesson.id")
    ProgressVideo toEntity(ProgressVideoRequest request);

    // Entity -> Response
    @Mapping(source = "account.id", target = "accountId")
    @Mapping(source = "lesson.id", target = "lessonId")
    @Mapping(source = "lesson.title", target = "lessonTitle")
    ProgressVideoResponse toResponse(ProgressVideo entity);

    List<ProgressVideo> toEntityList(List<ProgressVideoRequest> requests);
    
    List<ProgressVideoResponse> toResponseList(List<ProgressVideo> entities);
}
