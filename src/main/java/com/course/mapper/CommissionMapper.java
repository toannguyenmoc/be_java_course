package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;

import com.course.model.Commission;
import com.course.request.CommissionRequest;
import com.course.response.CommissionResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CommissionMapper {
	
	// CourseRequest -> Course (Entity)
	@Mappings({
	    @Mapping(source = "accountId", target = "account.id")
	})
    Commission toEntity(CommissionRequest dto);

    // Course -> CourseResponse (Response DTO)
	@Mappings({
	    @Mapping(source = "account.id", target = "accountId"),
	    @Mapping(source = "account.fullname", target = "fullname")
    })
	CommissionResponse toResponse(Commission commission);

    // List mapping
    List<CommissionResponse> toResponseList(List<Commission> commissions);

    List<Commission> toEntityList(List<CommissionRequest> requests);

}
