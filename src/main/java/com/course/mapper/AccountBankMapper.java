package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.AccountBank;
import com.course.request.AccountBankRequest;
import com.course.response.AccountBankResponse;

@Mapper(componentModel = "spring", 
		unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountBankMapper {
	
    @Mapping(source = "accountId", target = "account.id")
    AccountBank toEntity(AccountBankRequest accountBankRequest);

    @Mapping(source = "account.id", target = "accountId")
    AccountBankResponse toResponse(AccountBank accountBank);

    // List mapping
    List<AccountBankResponse> toResponseList(List<AccountBank> accountBanks);

    List<AccountBank> toEntityList(List<AccountBankRequest> requests);
}
