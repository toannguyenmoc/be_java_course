package com.course.mapper;

import java.util.List;

import org.mapstruct.*;
import com.course.model.Category;
import com.course.request.CategoryRequest;
import com.course.response.CategoryResponse;

@Mapper(componentModel = "spring", unmappedTargetPolicy = ReportingPolicy.IGNORE)
public interface CategoryMapper {

    // Request -> Entity
    Category toEntity(CategoryRequest request);

    // Entity -> Response
    CategoryResponse toResponse(Category category);

    List<CategoryResponse> toResponseList(List<Category> categories);

    List<Category> toEntityList(List<CategoryRequest> requests);

}
