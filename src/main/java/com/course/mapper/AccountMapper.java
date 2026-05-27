package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Named;
import org.mapstruct.ReportingPolicy;
import com.course.model.Account;
import com.course.model.Role;
import com.course.request.AccountRequest;
import com.course.request.RegisterRequest;
import com.course.response.AccountResponse;
import com.course.response.aggregate.AccountBalanceResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountMapper {
	
    @Mapping(source = "roleId", target = "role", qualifiedByName = "mapRole")
    Account toEntityRegister(RegisterRequest request);

    Account toEntity(AccountRequest request);
    
    @Mapping(source = "role.roleName", target = "roleName")
    AccountResponse toResponse(Account entity);
    List<AccountResponse> toResponseList(List<Account> entities);
    
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "email", ignore = true)        
    @Mapping(target = "password", ignore = true)    
    @Mapping(target = "role", ignore = true)         // Không cho phép cập nhật role từ DTO (giữ role cũ)
    @Mapping(target = "blance", ignore = true)       // Giữ lại balance cũ
    @Mapping(target = "createdAt", ignore = true)    // Giữ lại thời gian tạo
    @Mapping(target = "provider", ignore = true)     // Giữ lại provider
    void updateAccountFromRequest(AccountRequest request, @MappingTarget Account entity);

    @Named("mapRole")
    public static Role mapRole(Integer roleId) {
        if (roleId == null) return null;
        Role role = new Role();
        role.setId(roleId);
        return role;
    }
    
    @Mapping(source = "blance", target = "balance")
    AccountBalanceResponse toBalanceResponse(Account entity);
    
    default AccountBalanceResponse toBalanceResponse(Account entity, boolean hasPending) {
        return AccountBalanceResponse.builder()
                .balance(entity.getBlance())
                .hasPending(hasPending)
                .build();
    }
}
