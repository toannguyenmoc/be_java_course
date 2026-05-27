package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.AccountCourseProgress;
import com.course.response.AccountCourseProgressResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface AccountCourseProgressMapper {

    @Mapping(source = "courseRegistration.id", target = "courseRegistrationId")
    AccountCourseProgressResponse toResponse(AccountCourseProgress courseProgressModel);


    List<AccountCourseProgressResponse> toResponseList(List<AccountCourseProgress> list);
    
}
