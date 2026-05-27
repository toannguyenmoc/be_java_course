package com.course.service.iface;

import java.util.Date;
import java.util.List;

import org.springframework.data.domain.Pageable;

import com.course.model.Account;
import com.course.payload.PaginationResponse;
import com.course.request.AccountRequest;
import com.course.request.ChangePasswordRequest;
import com.course.request.RegisterRequest;
import com.course.response.AccountResponse;
import com.course.response.AccountStatusResponse;
import com.course.response.aggregate.AccountBalanceResponse;

public interface IAccountService {
	public AccountResponse register(RegisterRequest account);

	public Account findOrCreateAccount(String email, String fullname);

    public PaginationResponse<AccountResponse> findAll(
    		Pageable pageable,
            String email,
            String fullname,
            String phone,
            Boolean gender,
            Date birthday,
            Date createdAt,
            Boolean active,
            String provider,
            Integer roleId);

    public AccountResponse update(Integer id, AccountRequest account);

    public AccountResponse findById(Integer id);

    public AccountResponse deleteById(Integer id);
    
    public List<AccountResponse> findAllStudents();
    public List<AccountResponse> findAllTeachers();
    public void deleteAllStudents();
    public void deleteAllTeachers();

    public AccountResponse blockAccount(Integer id);
    
    public boolean isAdmin(String email);
    AccountBalanceResponse getBalance(Integer id);
    
    public boolean existsByEmail(String email);

    public void updatePassword(String email, String newPassword);
    
    public void changePassword(ChangePasswordRequest request);
    
    public AccountStatusResponse checkAccountStatus(String email);

}
