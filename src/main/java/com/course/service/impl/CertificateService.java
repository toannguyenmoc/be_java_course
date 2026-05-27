package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.CertificateMapper;
import com.course.mapper.aggregate.CertificateInfoMapper;
import com.course.model.Certificate;
import com.course.model.CourseRegistration;
import com.course.payload.PaginationResponse;
import com.course.repository.CertificateRepository;
import com.course.repository.CourseRegistrationRepository;
import com.course.request.CertificateRequest;
import com.course.response.CertificateResponse;
import com.course.response.aggregate.CertificateInfoResponse;
import com.course.service.filter.FCertificateService;
import com.course.service.iface.ICertificateService;

@Service
public class CertificateService implements ICertificateService {

	@Autowired
	private CertificateRepository certificateRepository;

	@Autowired
	private CertificateMapper certificateMapper;
	
	@Autowired
    private CourseRegistrationRepository courseRegistrationRepository;

    @Autowired
    private CertificateInfoMapper certificateInfoMapper;

	@Override
	public CertificateResponse create(CertificateRequest request, String certificateKey) {

		Certificate existing = certificateRepository.findByCourseRegistrationId(request.getCourseRegistrationId());

		if (existing != null) {
			return certificateMapper.toResponse(existing);
		}

		// Nếu chưa có thì tạo mới
		Certificate entity = certificateMapper.toEntity(request);
		entity.setImageUrl(certificateKey);

		Certificate saved = certificateRepository.save(entity);
		return certificateMapper.toResponse(saved);
	}

	@Override
	public CertificateResponse delete(Integer id) {
		CertificateResponse dto = findById(id);
		certificateRepository.deleteById(id);
		return dto;
	}

	@Override
	public PaginationResponse<CertificateResponse> findAll(Pageable pageable, String name, String issuer,
			Date issuedFrom, Date issuedTo, Date createdFrom, Date createdTo) {
		Specification<Certificate> spec = FCertificateService.filterSpec(name, issuer, issuedFrom, issuedTo,
				createdFrom, createdTo);

		Page<Certificate> pageResult = certificateRepository.findAll(spec, pageable);
		List<CertificateResponse> dtos = certificateMapper.toResponseList(pageResult.getContent());

		return PaginationResponse.<CertificateResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
	}

	@Override
	public CertificateResponse findById(Integer id) {
		Certificate entity = certificateRepository.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Certificate not found"));
		return certificateMapper.toResponse(entity);
	}

	@Override
	public CertificateResponse update(Integer id, CertificateRequest request) {
		// đảm bảo tồn tại
		findById(id);
		Certificate entity = certificateMapper.toEntity(request);
		entity.setId(id);
		return certificateMapper.toResponse(certificateRepository.save(entity));
	}
	
	@Override
    public CertificateResponse checkCertificate(Integer courseRegistrationId) {
        Certificate existing = certificateRepository.findByCourseRegistrationId(courseRegistrationId);
        if (existing != null) {
            return certificateMapper.toResponse(existing);
        }
        return null; 
    }
	
	@Override
    public CertificateInfoResponse getCertificateInfo(Integer courseRegistrationId) {
        CourseRegistration registration = courseRegistrationRepository.findById(courseRegistrationId)
                .orElseThrow(() -> new IllegalArgumentException("CourseRegistration not found"));

        if (registration.getAccountCourseProgress().getTotalVideoCompleted() 
                < registration.getAccountCourseProgress().getTotalVideoCourse()) {
            throw new IllegalStateException("Course not completed yet");
        }

        return certificateInfoMapper.toCertificateInfoResponse(registration);
    }
}
