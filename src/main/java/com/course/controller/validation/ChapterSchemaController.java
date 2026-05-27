package com.course.controller.validation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.ChapterFirstRequest;
import com.course.request.ChapterRequest;
import com.course.service.SchemaService;
import com.course.service.impl.ChapterService;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/chapters/schema")
public class ChapterSchemaController {

	@Autowired
    private SchemaService schemaService;
	
	@Autowired
    private ChapterService chapterService;


    @GetMapping
    public JsonNode getChapterSchema() {
        return schemaService.generateSchemaWithRequired(ChapterRequest.class);
    }
    
    @GetMapping("/first")
    public JsonNode getChapterFirstSchema() {
        return schemaService.generateSchemaWithRequired(ChapterFirstRequest.class);
    }
    
    @GetMapping("/check-duplicate")
    public ResponseEntity<Boolean> checkDuplicateChapterOrder(
            @RequestParam Integer courseId,
            @RequestParam int chapterOrder
    ) {
        boolean exists = chapterService.isChapterOrderExists(courseId, chapterOrder);
        return ResponseEntity.ok(exists);
    }
    
    @GetMapping("/check-duplicate/{id}")
    public ResponseEntity<Boolean> checkDuplicateChapterOrderForUpdate(
            @PathVariable Integer id,
            @RequestParam Integer courseId,
            @RequestParam int chapterOrder
    ) {
        boolean exists = chapterService.isChapterOrderExistsForUpdate(id, courseId, chapterOrder);
        return ResponseEntity.ok(exists);
    }

}
