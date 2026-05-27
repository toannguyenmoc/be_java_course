package com.course.response.aggregate;

import lombok.Builder;
import lombok.Getter;
import lombok.Setter;

@Getter
@Setter
@Builder
public class AccountBalanceResponse {
    private double balance;
    private boolean hasPending;
}
