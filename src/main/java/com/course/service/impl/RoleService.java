package com.course.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.RoleMapper;
import com.course.model.Role;
import com.course.payload.PaginationResponse;
import com.course.repository.RoleRepository;
import com.course.request.RoleRequest;
import com.course.response.RoleResponse;
import com.course.service.filter.FRoleService;
import com.course.service.iface.IRoleService;

@Service
public class RoleService implements IRoleService {
	@Autowired
	private RoleRepository roleRepository;
	
	@Autowired
	private RoleMapper roleMapper;

	@Override
	public RoleResponse create(RoleRequest request) {
		Role role = roleMapper.toEntity(request);
		return roleMapper.toResponse(roleRepository.save(role));
	}

	@Override
	public RoleResponse update(Integer id, RoleRequest request) {
		findById(id);
        Role role = roleMapper.toEntity(request);
        role.setId(id);
        return roleMapper.toResponse(roleRepository.save(role));
	}

	@Override
	public RoleResponse delete(Integer id) {
		RoleResponse dto = findById(id);
        roleRepository.deleteById(id);
        return dto;
	}

	@Override
	public RoleResponse findById(Integer id) {
		Role role = roleRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("ReportCourse not found"));
		return roleMapper.toResponse(role);
	}

	@Override
	public PaginationResponse<RoleResponse> findAll(Pageable pageable, String roleName) {
		Specification<Role> spec = FRoleService.filterSpec(roleName);
		
		Page<Role> pageResult = roleRepository.findAll(spec, pageable);

        List<RoleResponse> dtos = roleMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<RoleResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }
}
