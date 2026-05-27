package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import com.course.request.AccountBankRequest;
import com.course.response.AccountBankResponse;
import com.course.payload.PaginationResponse;

@Service
public interface IAccountBankService {
    
    AccountBankResponse create(AccountBankRequest accountBankRequest);

    PaginationResponse<AccountBankResponse> findAll(
            Pageable pageable,
            String bankCode,
            String bankName,
            String accountNumber,
            String accountHolder,
            Date createdFrom,
            Date createdTo,
            Boolean defaultBank,
            Integer accountId
    );

    AccountBankResponse update(Integer id, AccountBankRequest accountBankRequest);

    AccountBankResponse findById(Integer id);

    AccountBankResponse deleteById(Integer id);
   
    boolean checkAccountNumberExists(
            Integer accountId,
            String accountNumber,
            Integer excludeId
    );
}
