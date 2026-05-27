package com.course.service.filter;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.model.TransactionLog;

@Service
public class FTransactionLogService {

    public static Specification<TransactionLog> filterSpec(
            Integer id,
            String transactionCode,
            Double amount,
            Double amountFrom,
            Double amountTo,
            String accountHolder,
            String accountBankNumber,
            String bankName,
            String bankTransactionCode,
            String description,
            Date createdFrom,
            Date createdTo,
            Date approvedFrom,
            Date approvedTo,
            Integer status,
            Integer accountId,
            Integer courseRegistrationId,
            Integer courseId
    ) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            query.distinct(true);

            // id
            if (id != null) {
                predicates.add(cb.equal(root.get("id"), id));
            }

            // transactionCode
            if (transactionCode != null && !transactionCode.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("transactionCode")), "%" + transactionCode.toLowerCase() + "%"));
            }

            // amount chính xác
            if (amount != null) {
                predicates.add(cb.equal(root.get("amount"), amount));
            }

            // amount khoảng
            if (amountFrom != null && amountTo != null) {
                predicates.add(cb.between(root.get("amount"), amountFrom, amountTo));
            } else if (amountFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("amount"), amountFrom));
            } else if (amountTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("amount"), amountTo));
            }

            // accountHolder
            if (accountHolder != null && !accountHolder.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("accountHolder")), "%" + accountHolder.toLowerCase() + "%"));
            }

            // accountBankNumber
            if (accountBankNumber != null && !accountBankNumber.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("accountBankNumber")), "%" + accountBankNumber.toLowerCase() + "%"));
            }

            // bankName
            if (bankName != null && !bankName.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("bankName")), "%" + bankName.toLowerCase() + "%"));
            }

            // bankTransactionCode
            if (bankTransactionCode != null && !bankTransactionCode.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("bankTransactionCode")), "%" + bankTransactionCode.toLowerCase() + "%"));
            }

            // description
            if (description != null && !description.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("description")), "%" + description.toLowerCase() + "%"));
            }

            // createdAt
            if (createdFrom != null && createdTo != null) {
                predicates.add(cb.between(root.get("createdAt"), createdFrom, createdTo));
            } else if (createdFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("createdAt"), createdFrom));
            } else if (createdTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("createdAt"), createdTo));
            }

            // approvedAt
            if (approvedFrom != null && approvedTo != null) {
                predicates.add(cb.between(root.get("approvedAt"), approvedFrom, approvedTo));
            } else if (approvedFrom != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("approvedAt"), approvedFrom));
            } else if (approvedTo != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("approvedAt"), approvedTo));
            }

            // status
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }

            // accountId
            if (accountId != null) {
                predicates.add(cb.equal(root.get("account").get("id"), accountId));
            }

            // courseRegistrationId
            if (courseRegistrationId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("id"), courseRegistrationId));
            }

            // courseId
            if (courseId != null) {
                predicates.add(cb.equal(root.get("courseRegistration").get("course").get("id"), courseId));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
