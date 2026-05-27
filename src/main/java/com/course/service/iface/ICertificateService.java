package com.course.service.iface;

import java.util.Date;

import org.springframework.stereotype.Service;
import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.CertificateRequest;
import com.course.response.CertificateResponse;
import com.course.response.aggregate.CertificateInfoResponse;

@Service
public interface ICertificateService {
    
    CertificateResponse create(CertificateRequest request, String certificateKey);

    CertificateResponse delete(Integer id);

    PaginationResponse<CertificateResponse> findAll(
            Pageable pageable,
            String name,
            String issuer,
            Date issuedFrom,
            Date issuedTo,
            Date createdFrom,
            Date createdTo
    );

    CertificateResponse findById(Integer id);

    CertificateResponse update(Integer id, CertificateRequest request);
    
    CertificateResponse checkCertificate(Integer courseRegistrationId);
    
    CertificateInfoResponse getCertificateInfo(Integer courseRegistrationId);
}
