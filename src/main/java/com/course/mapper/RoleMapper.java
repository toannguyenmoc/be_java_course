package com.course.mapper;

import java.util.List;
import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;
import com.course.model.Role;
import com.course.request.RoleRequest;
import com.course.response.RoleResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface RoleMapper {
	// Request -> Entity
	Role toEntity(RoleRequest request);

	// Entity -> Response
	RoleResponse toResponse(Role role);

	List<RoleResponse> toResponseList(List<Role> reviews);

	List<Role> toEntityList(List<RoleRequest> requests);

}
