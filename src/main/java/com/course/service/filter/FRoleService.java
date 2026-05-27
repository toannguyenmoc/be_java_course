package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;

import com.course.model.Role;

import jakarta.persistence.criteria.Predicate;

public class FRoleService {
	 public static Specification<Role> filterSpec(String roleName) {

	        return (root, query, cb) -> {
	            List<Predicate> predicates = new ArrayList<>();

	            if (roleName != null && !roleName.isBlank()) {
	                predicates.add(cb.like(cb.lower(root.get("roleName")), "%" + roleName.toLowerCase() + "%"));
	            }

	            return cb.and(predicates.toArray(new Predicate[0]));
	        };
	    }

}
