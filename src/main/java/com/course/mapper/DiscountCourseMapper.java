package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.model.DiscountCourse;
import com.course.request.DiscountCourseRequest;
import com.course.response.DiscountCourseResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface DiscountCourseMapper {

    // Request -> Entity
    @Mapping(source = "courseId", target = "course.id")
    DiscountCourse toEntity(DiscountCourseRequest request);

    // Entity -> Response
    @Mapping(source = "discount.account.id", target = "accountId")
    @Mapping(source = "course.id", target = "courseId")
    @Mapping(source = "course.title", target = "courseTitle")
    @Mapping(source = "discount.id", target = "discountId")
    @Mapping(source = "discount.title", target = "discountTitle")
    DiscountCourseResponse toResponse(DiscountCourse entity);

    // List mapping
    List<DiscountCourseResponse> toResponseList(List<DiscountCourse> entities);
    List<DiscountCourse> toEntityList(List<DiscountCourseRequest> requests);
}
