package com.course.response;

import java.util.Date;
import java.util.Map;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@AllArgsConstructor
@NoArgsConstructor
@Getter
@Setter
@Builder
public class TransactionLogResponse {
    private Integer id;
    private String transactionCode;
    private double amount;
    private String accountHolder;
    private String accountBankNumber;
    private String bankName;
    private String qrImage;
    private String bankTransactionCode;
    private String description;
    private Date createdAt;
    private Date approvedAt;
    private int status;
    private String statusName;

    private Integer accountId;
    private String fullname;


    private Map<String, Object> courseRegistration;

}
