package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import com.course.model.CertificateType;

public interface CertificateTypeRepository extends JpaRepository<CertificateType, Integer>, JpaSpecificationExecutor<CertificateType> {
	boolean existsByName(String slug);
	boolean existsByNameAndIdNot(String slug, Integer id);
	int countByActiveTrue();
}
