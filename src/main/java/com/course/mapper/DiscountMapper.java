package com.course.mapper;

import java.util.List;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.Mappings;
import org.mapstruct.ReportingPolicy;

import com.course.model.Discount;
import com.course.request.DiscountRequest;
import com.course.response.DiscountResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE, uses = { DiscountCourseMapper.class })
public interface DiscountMapper {
	
	@Mappings({
		@Mapping(target = "account.id", source = "accountId")
	})
    Discount toEntity(DiscountRequest dto);

	@Mappings({
		@Mapping(target = "accountId", source = "account.id"),
		@Mapping(target = "accountName", source = "account.fullname")
    })
	DiscountResponse toResponse(Discount discount);

    // List mapping
    List<DiscountResponse> toResponseList(List<Discount> discount);

    List<Discount> toEntityList(List<DiscountRequest> requests);
    
    @Mappings({
        @Mapping(target = "id", ignore = true),
        @Mapping(target = "account.id", source = "accountId"),
        @Mapping(target = "discountCourses", ignore = true)
    })
    void updateEntityFromDto(DiscountRequest dto, @MappingTarget Discount entity);

}
