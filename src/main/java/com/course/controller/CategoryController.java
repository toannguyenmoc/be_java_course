package com.course.controller;

import java.util.Date;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.payload.PaginationResponse;
import com.course.request.CategoryRequest;
import com.course.response.CategoryResponse;
import com.course.service.iface.ICategoryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/categories")
public class CategoryController {

    @Autowired
    private ICategoryService iCategoryService;

    // Lấy danh sách categories có filter + phân trang
    @GetMapping
    public ResponseEntity<PaginationResponse<CategoryResponse>> getFilteredCategories(
            @RequestParam(name = "name", required = false) String name,
            @RequestParam(name = "slug", required = false) String slug,
            @RequestParam(name = "createdFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdFrom,
            @RequestParam(name = "createdTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date createdTo,
            @RequestParam(name = "updatedFrom", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedFrom,
            @RequestParam(name = "updatedTo", required = false)
                @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) Date updatedTo,
            Pageable pageable
    ) {
        return ResponseEntity.ok(iCategoryService.findAll(
                pageable, name, slug,
                createdFrom, createdTo, updatedFrom, updatedTo
        ));
    }

    // Lấy chi tiết 1 category
    @GetMapping("/{id}")
    public ResponseEntity<CategoryResponse> getCategoryById(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCategoryService.findById(id));
    }

    // Tạo mới category (admin)
    @PostMapping
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request) {
        return ResponseEntity.ok(iCategoryService.create(request));
    }

    // Cập nhật category (admin)
    @PutMapping("/{id}")
    public ResponseEntity<CategoryResponse> updateCategory(
            @PathVariable("id") Integer id,
            @Valid @RequestBody CategoryRequest request
    ) {
        return ResponseEntity.ok(iCategoryService.update(id, request));
    }

    // Xóa category (admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<CategoryResponse> deleteCategory(@PathVariable("id") Integer id) {
        return ResponseEntity.ok(iCategoryService.delete(id));
    }
    

}
