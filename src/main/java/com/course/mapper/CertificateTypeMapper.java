package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.ReportingPolicy;

import com.course.model.CertificateType;
import com.course.request.CertificateTypeRequest;
import com.course.response.CertificateTypeResponse;


@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CertificateTypeMapper {

    // Request -> Entity
    CertificateType toEntity(CertificateTypeRequest request);

    // Entity -> Response
    CertificateTypeResponse toResponse(CertificateType certificateType);

    List<CertificateTypeResponse> toResponseList(List<CertificateType> certificateTypes);

    List<CertificateType> toEntityList(List<CertificateTypeRequest> requests);

}
