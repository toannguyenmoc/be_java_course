package com.course.service.filter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Commission;

import jakarta.persistence.criteria.Predicate;

@Service
public class FCommissionService {

	public static Specification<Commission> filterSpec(String keyword, 

			Double commissionPercent, Date createdAt,

			Date applicableDate, Integer accountId) {
		return (root, query, cb) -> {
			List<Predicate> predicates = new ArrayList<>();

			// tránh duplicate khi sau này có join
			query.distinct(true);
			 query.orderBy(cb.asc(root.get("applicableDate")));
			 if (keyword != null && !keyword.isBlank()) {
	                Predicate titlePredicate = cb.like(cb.lower(root.get("title")), "%" + keyword.toLowerCase() + "%");
	                Predicate descPredicate = cb.like(cb.lower(root.get("description")), "%" + keyword.toLowerCase() + "%");
	                Predicate shortDescPredicate = cb.like(cb.lower(root.get("shortDescription")), "%" + keyword.toLowerCase() + "%");
	                predicates.add(cb.or(titlePredicate, descPredicate, shortDescPredicate));
	            }
			// Lọc theo khoảng giá
			if (commissionPercent != null) {
				predicates.add(cb.greaterThanOrEqualTo(root.get("commissionPercent"), commissionPercent));
			}
		

			// Lọc theo account
			if (accountId != null) {
				predicates.add(cb.equal(root.get("account").get("id"), accountId));
			}

			// Lọc theo category
		
			// Lọc theo ngày tạo (trong cùng ngày)
			if (createdAt != null) {
				Calendar cal = Calendar.getInstance();
				cal.setTime(createdAt);
				cal.add(Calendar.DATE, 1);
				Date nextDay = cal.getTime();

				predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdAt));
				predicates.add(cb.lessThan(root.get("createdAt"), nextDay));
			}

			// Lọc theo ngày cập nhật (trong cùng ngày)
			if (applicableDate != null) {
				Calendar cal = Calendar.getInstance();
				cal.setTime(applicableDate);
				cal.add(Calendar.DATE, 1);
				Date nextDay = cal.getTime();

				predicates.add(cb.greaterThanOrEqualTo(root.get("applicableDate"), applicableDate));
				predicates.add(cb.lessThan(root.get("applicableDate"), nextDay));
			}

			

			return cb.and(predicates.toArray(new Predicate[0]));
		};
	}

}
