package com.course.controller.validation;

import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;

import com.course.service.SchemaService;
import com.course.service.SlugService;
import com.course.request.CategoryRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/categories/schema")
@RequiredArgsConstructor
public class CategorySchemaController {

    private final SchemaService schemaService;
    private final SlugService slugService;

    @GetMapping
    public JsonNode getCategorySchema() {
        return schemaService.generateSchemaWithRequired(CategoryRequest.class);
    }
    
    @GetMapping("/check-slug")
    public ResponseEntity<Boolean> checkCategorySlug(
            @RequestParam String slug
    ) {
        boolean available = slugService.isCategorySlugAvailable(slug.trim());
        return ResponseEntity.ok(available);
    }

    @GetMapping("/check-slug/{categoryId}")
    public ResponseEntity<Boolean> checkCategorySlugForUpdate(
            @PathVariable Integer categoryId,
            @RequestParam String slug
    ) {
        boolean available = slugService.isCategorySlugAvailableForUpdate(slug.trim(), categoryId);
        return ResponseEntity.ok(available);
    }

}
