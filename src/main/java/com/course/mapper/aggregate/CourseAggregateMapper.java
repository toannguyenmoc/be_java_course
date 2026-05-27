package com.course.mapper.aggregate;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.ReportingPolicy;

import com.course.response.aggregate.CourseDetailsResponse;
import com.course.mapper.CourseMapper;
import com.course.model.Course;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = CourseMapper.class)
public interface CourseAggregateMapper {

	@Mapping(target = "accountId", source = "account.id")
    @Mapping(target = "fullname", source = "account.fullname")
    @Mapping(target = "categoryId", source = "category.id")
    @Mapping(target = "categoryName", source = "category.name")
	CourseDetailsResponse toDetailsResponse(Course course);
}
