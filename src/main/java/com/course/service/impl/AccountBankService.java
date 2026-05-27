package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.AccountBankMapper;
import com.course.model.AccountBank;
import com.course.payload.PaginationResponse;
import com.course.repository.AccountBankRepository;
import com.course.request.AccountBankRequest;
import com.course.response.AccountBankResponse;
import com.course.service.filter.FAccountBankService;
import com.course.service.iface.IAccountBankService;

@Service
public class AccountBankService implements IAccountBankService {

    @Autowired
    private AccountBankRepository accountBankRepository;

    @Autowired
    private AccountBankMapper accountBankMapper;

    @Override
    public AccountBankResponse create(AccountBankRequest request) {
        int accountId = request.getAccountId();

        int count = accountBankRepository.countByAccountId(accountId);
        if (count >= 3) {
            throw new IllegalStateException("Mỗi tài khoản chỉ được thêm tối đa 3 ngân hàng.");
        }

        if (accountBankRepository.existsByAccountIdAndAccountNumber(accountId, request.getAccountNumber())) {
            throw new IllegalArgumentException("Số tài khoản đã tồn tại cho người dùng này.");
        }

        if (Boolean.TRUE.equals(request.getDefaultBank())) {
            accountBankRepository.unsetDefaultForAccount(accountId);
        }

        AccountBank entity = accountBankMapper.toEntity(request);
        AccountBank saved = accountBankRepository.save(entity);
        return accountBankMapper.toResponse(saved);
    }

    @Override
    public PaginationResponse<AccountBankResponse> findAll(
            Pageable pageable,
            String bankCode,
            String bankName,
            String accountNumber,
            String accountHolder,
            Date createdFrom,
            Date createdTo,
            Boolean defaultBank,
            Integer accountId
    ) {
        Specification<AccountBank> spec = FAccountBankService.filterSpec(
                bankCode,
                bankName,
                accountNumber,
                accountHolder,
                createdFrom,
                createdTo,
                defaultBank,
                accountId
        );

        Page<AccountBank> pageResult = accountBankRepository.findAll(spec, pageable);
        List<AccountBankResponse> dtos = accountBankMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<AccountBankResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public AccountBankResponse update(Integer id, AccountBankRequest request) {
        AccountBank existing = accountBankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản ngân hàng"));

        int accountId = request.getAccountId();

        if (!existing.getAccountNumber().equals(request.getAccountNumber()) &&
                accountBankRepository.existsByAccountIdAndAccountNumber(accountId, request.getAccountNumber())) {
            throw new IllegalArgumentException("Số tài khoản đã tồn tại cho người dùng này.");
        }

        if (Boolean.TRUE.equals(request.getDefaultBank())) {
            accountBankRepository.unsetDefaultForAccount(accountId);
        }

        AccountBank updated = accountBankMapper.toEntity(request);
        updated.setId(id);
        AccountBank saved = accountBankRepository.save(updated);
        return accountBankMapper.toResponse(saved);
    }

    @Override
    public AccountBankResponse findById(Integer id) {
        AccountBank accountBank = accountBankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy ngân hàng của tài khoản"));
        return accountBankMapper.toResponse(accountBank);
    }
    

    @Override
    public AccountBankResponse deleteById(Integer id) {
        AccountBank bank = accountBankRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy tài khoản ngân hàng"));

        boolean wasDefault = bank.getDefaultBank();
        int accountId = bank.getAccount().getId();

        accountBankRepository.deleteById(id);

        if (wasDefault) {
            List<AccountBank> others = accountBankRepository.findByAccountId(accountId);
            if (!others.isEmpty()) {
                AccountBank fallback = others.get(0);
                fallback.setDefaultBank(true);
                accountBankRepository.save(fallback);
            }
        }

        return accountBankMapper.toResponse(bank);
    }
    @Override
    public boolean checkAccountNumberExists(
            Integer accountId,
            String accountNumber,
            Integer excludeId
    ) {
        if (excludeId != null) {
            return accountBankRepository
                    .existsByAccountIdAndAccountNumberAndIdNot(
                            accountId, accountNumber, excludeId
                    );
        }
        return accountBankRepository
                .existsByAccountIdAndAccountNumber(accountId, accountNumber);
    }

    
}
