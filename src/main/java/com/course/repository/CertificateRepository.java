package com.course.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.course.model.Certificate;

public interface CertificateRepository extends JpaRepository<Certificate, Integer>, JpaSpecificationExecutor<Certificate> {
	
	Certificate findByCourseRegistrationId(Integer courseRegistrationId);
	
	@Query("SELECT c.imageUrl FROM Certificate c WHERE c.uuid = :uuid")
	String findImageUrlByUuid(@Param("uuid") String uuid);

}
