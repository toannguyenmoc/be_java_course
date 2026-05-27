package com.course.service.iface;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.payload.PaginationResponse;
import com.course.request.RoleRequest;
import com.course.response.RoleResponse;

@Service
public interface IRoleService {
	RoleResponse create(RoleRequest request);

	RoleResponse update(Integer id, RoleRequest request);

	RoleResponse delete(Integer id);

	RoleResponse findById(Integer id);

    PaginationResponse<RoleResponse> findAll(
            Pageable pageable,
            String roleName
    );

}
