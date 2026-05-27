package com.course.service.iface;

import org.springframework.data.domain.Pageable;
import com.course.payload.PaginationResponse;
import com.course.request.CertificateTypeRequest;
import com.course.response.CertificateTypeResponse;

public interface ICertificateTypeService {
	CertificateTypeResponse create(CertificateTypeRequest request);

	CertificateTypeResponse update(Integer id, CertificateTypeRequest request);

	CertificateTypeResponse delete(Integer id);

	CertificateTypeResponse findById(Integer id);

	PaginationResponse<CertificateTypeResponse> findAll(Pageable pageable, String name);

}
