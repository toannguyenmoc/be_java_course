package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.AccountBank;

@Service
public class FAccountBankService {

    public static Specification<AccountBank> filterSpec(
            String bankCode,
            String bankName,
            String accountNumber,
            String accountHolder,
            Date createdFrom,
            Date createdTo,
            Boolean defaultBank,
            Integer accountId   // thêm tham số accountId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            query.distinct(true);

            // Lọc theo mã ngân hàng
            if (bankCode != null && !bankCode.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("bankCode")), "%" + bankCode.toLowerCase() + "%"));
            }

            // Lọc theo tên ngân hàng
            if (bankName != null && !bankName.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("bankName")), "%" + bankName.toLowerCase() + "%"));
            }

            // Lọc theo số tài khoản
            if (accountNumber != null && !accountNumber.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("accountNumber")), "%" + accountNumber.toLowerCase() + "%"));
            }

            // Lọc theo chủ tài khoản
            if (accountHolder != null && !accountHolder.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("accountHolder")), "%" + accountHolder.toLowerCase() + "%"));
            }

            // Lọc theo khoảng ngày tạo
            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("createdAt"), createdFrom, createdTo));
            } else if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            } else if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }

            // Lọc theo trạng thái defaultBank
            if (defaultBank != null) {
                predicates.add(cb.equal(root.get("defaultBank"), defaultBank));
            }

            // Lọc theo accountId
            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
