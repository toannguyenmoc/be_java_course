package com.course.service.filter;

import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.List;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.Account;

@Service
public class FAccountService {
	
	public static Specification<Account> filterSpec(
            String email,
            String fullname,
            String phone,
            Boolean gender,
            Date birthday,
            Date createdAt,
            Boolean active,
            String provider,
            Integer roleId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            // Lọc theo email
            if (email != null && !email.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("email")), "%" + email.toLowerCase() + "%"));
            }

            // Lọc theo fullname
            if (fullname != null && !fullname.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("fullname")), "%" + fullname.toLowerCase() + "%"));
            }

            // Lọc theo số điện thoại
            if (phone != null && !phone.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("phone")), "%" + phone.toLowerCase() + "%"));
            }

            // Lọc theo giới tính
            if (gender != null) {
                predicates.add(cb.equal(root.get("gender"), gender));
            }

            // Lọc theo provider (Google, Facebook, Local, v.v.)
            if (provider != null && !provider.isBlank()) {
                predicates.add(cb.equal(cb.lower(root.get("provider")), provider.toLowerCase()));
            }

            // Lọc theo trạng thái kích hoạt
            if (active != null) {
                predicates.add(cb.equal(root.get("active"), active));
            }

            // Lọc theo roleId
            if (roleId != null) {
                predicates.add(cb.equal(root.get("role").get("id"), roleId));
            }

            // Lọc theo ngày sinh (trong cùng ngày)
            if (birthday != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(birthday);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("birthday"), birthday));
                predicates.add(cb.lessThan(root.get("birthday"), nextDay));
            }

            // Lọc theo ngày tạo (trong cùng ngày)
            if (createdAt != null) {
                Calendar cal = Calendar.getInstance();
                cal.setTime(createdAt);
                cal.add(Calendar.DATE, 1);
                Date nextDay = cal.getTime();

                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdAt));
                predicates.add(cb.lessThan(root.get("createdAt"), nextDay));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
