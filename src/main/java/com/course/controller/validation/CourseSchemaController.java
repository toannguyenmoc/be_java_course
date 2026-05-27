package com.course.controller.validation;

import com.fasterxml.jackson.databind.JsonNode;
import com.course.service.SchemaService;
import com.course.service.SlugService;
import com.course.request.CourseRequest;
import com.course.request.CourseFirstRequest;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/courses/schema")
@RequiredArgsConstructor
public class CourseSchemaController {

    private final SchemaService schemaService;
    private final SlugService slugService;

    @GetMapping
    public JsonNode getCourseSchema() {
        return schemaService.generateSchemaWithRequired(CourseRequest.class);
    }

    @GetMapping("/first")
    public JsonNode getCourseFirstSchema() {
        return schemaService.generateSchemaWithRequired(CourseFirstRequest.class);
    }

    // Kiểm tra slug khi tạo mới
    @GetMapping("/check-slug")
    public ResponseEntity<Boolean> checkCourseSlug(
            @RequestParam String slug
    ) {
        boolean available = slugService.isCourseSlugAvailable(slug.trim());
        return ResponseEntity.ok(available);
    }

    @GetMapping("/check-slug/{courseId}")
    public ResponseEntity<Boolean> checkCourseSlugForUpdate(
            @PathVariable Integer courseId,
            @RequestParam String slug
    ) {
        boolean available = slugService.isCourseSlugAvailableForUpdate(slug.trim(), courseId);
        return ResponseEntity.ok(available);
    }

}
