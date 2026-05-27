package com.course.controller.validation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.CommissionRequest;
import com.course.service.SchemaService;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/commissions/schema")
public class CommissionSchemaController {

	private final SchemaService schemaService;

	public CommissionSchemaController(SchemaService schemaService) {
		this.schemaService = schemaService;
	}

	@GetMapping
	public JsonNode getCommissionSchema() {
		return schemaService.generateSchemaWithRequired(CommissionRequest.class);
	}

}
