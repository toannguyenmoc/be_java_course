package com.course.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.transaction.annotation.Transactional;

import com.course.model.AccountBank;

public interface AccountBankRepository extends JpaRepository<AccountBank, Integer>, JpaSpecificationExecutor<AccountBank> {

	@Modifying
	@Transactional
	@Query("UPDATE AccountBank ab SET ab.defaultBank = false WHERE ab.account.id = :accountId")
	void unsetDefaultForAccount(@Param("accountId") Integer accountId);
	
	List<AccountBank> findByAccountId(Integer accountId);

    Optional<AccountBank> findByAccountIdAndDefaultBankTrue(Integer accountId);

    Integer countByAccountId(Integer accountId);

    boolean existsByAccountIdAndAccountNumber(Integer accountId, String accountNumber);
 

    
    boolean existsByAccountIdAndAccountNumberAndIdNot(
            Integer accountId,
            String accountNumber,
            Integer id
    );
}
