package com.course.repository;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;


import com.course.model.Account;

public interface AccountRepository extends JpaRepository<Account, Integer>, JpaSpecificationExecutor<Account> {
	Optional<Account> findByEmail(String email);

	List<Account> findByRole_RoleNameIgnoreCase(String roleName);

	boolean existsByEmailAndRole_RoleName(String email, String roleName);

	boolean existsByEmail(String email);
	
	@Query("SELECT a.blance FROM Account a WHERE a.id = :id")
	Double findBalanceById(@Param("id") Integer id);


	double findBlanceById(Integer id);

}
