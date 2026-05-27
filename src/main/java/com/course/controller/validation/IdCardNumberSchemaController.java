package com.course.controller.validation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.course.model.InstructorRegistration;
import com.course.service.SchemaService;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/idCardNumber/schema")
@RequiredArgsConstructor
public class IdCardNumberSchemaController {
	private final SchemaService schemaService;

	@GetMapping
	public ResponseEntity<?> getSchema() {
		return ResponseEntity.ok(schemaService.generateSchemaWithRequired(InstructorRegistration.class));
	}
}
