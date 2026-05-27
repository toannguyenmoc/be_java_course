package com.course.service.iface;

import java.util.Date;

import org.springframework.data.domain.Pageable;

import com.course.payload.PaginationResponse;
import com.course.request.CategoryRequest;
import com.course.response.CategoryResponse;

public interface ICategoryService {

    CategoryResponse create(CategoryRequest request);

    CategoryResponse update(Integer id, CategoryRequest request);

    CategoryResponse delete(Integer id);

    CategoryResponse findById(Integer id);

    PaginationResponse<CategoryResponse> findAll(
            Pageable pageable,
            String name,
            String slug,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    );
    
    boolean checkSlug(String slug);
    
    boolean checkSlugForUpdate(String slug, Integer id);
    
}
