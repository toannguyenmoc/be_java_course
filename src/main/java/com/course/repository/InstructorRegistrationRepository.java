package com.course.repository;

import com.course.enums.RegistrationStatus;
import com.course.model.InstructorRegistration;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.Optional;

public interface InstructorRegistrationRepository extends JpaRepository<InstructorRegistration, Integer> {
    Optional<InstructorRegistration> findByAccountId(Integer accountId);
    Page<InstructorRegistration> findByStatus(RegistrationStatus status, Pageable pageable);
    boolean existsByAccountId(Integer accountId);
    boolean existsByIdCardNumber(String idCardNumber);
}
