package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;

import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Certificate;

@Service
public class FCertificateService {

    public static Specification<Certificate> filterSpec(
            String name,
            String issuer,
            Date issuedFrom,
            Date issuedTo,
            Date createdFrom,
            Date createdTo
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // tránh duplicate khi join
            query.distinct(true);

            // Lọc theo name
            if (name != null && !name.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("name")), "%" + name.toLowerCase() + "%"));
            }

            // Lọc theo issuer
            if (issuer != null && !issuer.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("issuer")), "%" + issuer.toLowerCase() + "%"));
            }

            // Lọc theo issuedAt (từ ngày - đến ngày)
            if (issuedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("issuedAt"), issuedFrom));
            }
            if (issuedTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("issuedAt"), issuedTo));
            }

            // Lọc theo createdAt (từ ngày - đến ngày)
            if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            }
            if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
