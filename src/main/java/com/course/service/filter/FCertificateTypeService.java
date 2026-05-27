package com.course.service.filter;

import java.util.ArrayList;
import java.util.List;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.CertificateType;
import jakarta.persistence.criteria.Predicate;

@Service
public class FCertificateTypeService {
	 public static Specification<CertificateType> filterSpec(
	            String name
	    ) {
	        return (root, query, cb) -> {
	            List<Predicate> predicates = new ArrayList<>();

	            query.distinct(true);
	            predicates.add(cb.isTrue(root.get("active")));
	            
	            // Lọc theo tên
	            if (name != null && !name.isBlank()) {
	                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
	            }

	            return cb.and(predicates.toArray(new Predicate[0]));
	        };
	    }
}
