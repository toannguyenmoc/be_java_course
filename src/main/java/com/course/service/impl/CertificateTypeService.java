package com.course.service.impl;

import java.util.List;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import com.course.exception.ResourceNotFoundException;
import com.course.mapper.CertificateTypeMapper;
import com.course.model.CertificateType;
import com.course.payload.PaginationResponse;
import com.course.repository.CertificateTypeRepository;
import com.course.request.CertificateTypeRequest;
import com.course.response.CertificateTypeResponse;
import com.course.service.filter.FCertificateTypeService;
import com.course.service.iface.ICertificateTypeService;

@Service
public class CertificateTypeService implements ICertificateTypeService {
	@Autowired
	private CertificateTypeRepository certificateTypeRepo;
	@Autowired
	private CertificateTypeMapper mapper;

	@Override
	public CertificateTypeResponse create(CertificateTypeRequest request) {
		CertificateType certificateType = mapper.toEntity(request);
		if (certificateTypeRepo.existsByName(request.getName())) {
			throw new RuntimeException("Tên loại chứng chỉ đã tồn tại!");
		}
		certificateType.setActive(true);
		return mapper.toResponse(certificateTypeRepo.save(certificateType));
	}

	@Override
	public CertificateTypeResponse update(Integer id, CertificateTypeRequest request) {
		CertificateType certificateType = certificateTypeRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found"));
		if (certificateTypeRepo.existsByNameAndIdNot(request.getName(), id)) {
			throw new RuntimeException("Tên loại chứng chỉ đã tồn tại!");
		}
		certificateType.setName(request.getName());
		return mapper.toResponse(certificateTypeRepo.save(certificateType));
	}

	@Override
	public CertificateTypeResponse delete(Integer id) {
		CertificateType certificateType = certificateTypeRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found"));

		certificateType.setActive(false);
	    certificateTypeRepo.save(certificateType);
	    return mapper.toResponse(certificateType);
	}

	@Override
	public CertificateTypeResponse findById(Integer id) {
		CertificateType certificateType = certificateTypeRepo.findById(id)
				.orElseThrow(() -> new ResourceNotFoundException("Category not found"));
		return mapper.toResponse(certificateType);
	}

	@Override
	public PaginationResponse<CertificateTypeResponse> findAll(Pageable pageable, String name) {
		Specification<CertificateType> spec = FCertificateTypeService.filterSpec(name);
		Page<CertificateType> pageResult = certificateTypeRepo.findAll(spec, pageable);
		List<CertificateTypeResponse> dtos = mapper.toResponseList(pageResult.getContent());
		return PaginationResponse.<CertificateTypeResponse>builder().data(dtos).currentPage(pageResult.getNumber())
				.totalItems(pageResult.getTotalElements()).totalPages(pageResult.getTotalPages()).build();
	}

}
