package com.course.controller.validation;

import com.fasterxml.jackson.databind.JsonNode;
import com.course.service.SchemaService;
import com.course.request.LessonRequest;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/lessons/schema")
public class LessonSchemaController {

	private final SchemaService schemaService;

	public LessonSchemaController(SchemaService schemaService) {
		this.schemaService = schemaService;
	}

	@GetMapping
	public JsonNode getLessonSchema() {
		return schemaService.generateSchemaWithRequired(LessonRequest.class);
	}

}
