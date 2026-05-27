package com.course.mapper.aggregate;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.CourseRegistration;
import com.course.response.aggregate.CertificateInfoResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CertificateInfoMapper {

    @Mapping(target = "studentName", source = "account.fullname")
    @Mapping(target = "courseName", source = "course.title")
    @Mapping(target = "instructor", source = "course.account.fullname")
    @Mapping(target = "courseRegistrationId", source = "id")
    @Mapping(target = "completedAt", source = "accountCourseProgress.updatedAt")
    CertificateInfoResponse toCertificateInfoResponse(CourseRegistration courseRegistration);
}
