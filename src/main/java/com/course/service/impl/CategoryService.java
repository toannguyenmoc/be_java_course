package com.course.service.impl;

import java.util.Date;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;

import com.course.exception.ResourceNotFoundException;
import com.course.mapper.CategoryMapper;
import com.course.model.Category;
import com.course.payload.PaginationResponse;
import com.course.repository.CategoryRepository;
import com.course.request.CategoryRequest;
import com.course.response.CategoryResponse;
import com.course.service.filter.FCategoryService;
import com.course.service.iface.ICategoryService;

@Service
public class CategoryService implements ICategoryService {

    @Autowired
    private CategoryRepository categoryRepository;

    @Autowired
    private CategoryMapper categoryMapper;

    @Override
    public CategoryResponse create(CategoryRequest request) {
    	
        Category category = categoryMapper.toEntity(request);
        
        category.setActive(true);
        
        return categoryMapper.toResponse(categoryRepository.save(category));
    }


    @Override
    public CategoryResponse update(Integer id, CategoryRequest request) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));

        // cập nhật các field từ request
        category.setName(request.getName());
        category.setSlug(request.getSlug());

        return categoryMapper.toResponse(categoryRepository.save(category));
    }

    @Override
    public CategoryResponse delete(Integer id) {
        CategoryResponse dto = findById(id);
        categoryRepository.deleteById(id);
        return dto;
    }

    @Override
    public PaginationResponse<CategoryResponse> findAll(
            Pageable pageable,
            String name,
            String slug,
            Date createdFrom,
            Date createdTo,
            Date updatedFrom,
            Date updatedTo
    ) {
        Specification<Category> spec = FCategoryService.filterSpec(
                name,
                slug,
                createdFrom,
                createdTo,
                updatedFrom,
                updatedTo
        );

        Page<Category> pageResult = categoryRepository.findAll(spec, pageable);
        List<CategoryResponse> dtos = categoryMapper.toResponseList(pageResult.getContent());

        return PaginationResponse.<CategoryResponse>builder()
                .data(dtos)
                .currentPage(pageResult.getNumber())
                .totalItems(pageResult.getTotalElements())
                .totalPages(pageResult.getTotalPages())
                .build();
    }

    @Override
    public CategoryResponse findById(Integer id) {
        Category category = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found"));
        return categoryMapper.toResponse(category);
    }
    
	@Override
	public boolean checkSlug(String slug) {
		if (slug == null || slug.trim().isEmpty())
			return false;
		return !categoryRepository.existsBySlug(slug.trim());
	}

	@Override
	public boolean checkSlugForUpdate(String slug, Integer id) {
		if (slug == null || slug.trim().isEmpty())
			return false;
		return !categoryRepository.existsBySlugAndIdNot(slug.trim(), id);
	}
	

}
