package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.mapstruct.ReportingPolicy;

import com.course.model.Certificate;
import com.course.request.CertificateRequest;
import com.course.response.CertificateResponse;

@Mapper(componentModel = "spring",
        unmappedTargetPolicy = ReportingPolicy.IGNORE,
        nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.SET_TO_NULL)
public interface CertificateMapper {

    // CertificateRequest -> Certificate (Entity)
	@Mapping(source = "courseRegistrationId", target = "courseRegistration.id")
    Certificate toEntity(CertificateRequest dto);

    // Certificate -> CertificateResponse
    CertificateResponse toResponse(Certificate entity);

    // List mapping
    List<CertificateResponse> toResponseList(List<Certificate> entities);

    List<Certificate> toEntityList(List<CertificateRequest> requests);
}
