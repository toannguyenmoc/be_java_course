package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.course.model.ReportReason;
import com.course.request.ReportReasonRequest;
import com.course.response.ReportReasonResponse;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface ReportReasonMapper {

    // Request -> Entity
    ReportReason toEntity(ReportReasonRequest dto);

    // Entity -> Response
    ReportReasonResponse toResponse(ReportReason entity);

    // List mapping
    List<ReportReasonResponse> toResponseList(List<ReportReason> entities);

    List<ReportReason> toEntityList(List<ReportReasonRequest> requests);
}
