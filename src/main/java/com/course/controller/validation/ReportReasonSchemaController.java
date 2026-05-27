package com.course.controller.validation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.ReportReasonRequest;
import com.course.service.SchemaService;
import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/report-reasons/schema")
@RequiredArgsConstructor
public class ReportReasonSchemaController {

	private final SchemaService schemaService;

	@GetMapping
	public JsonNode getReportReasonSchema() {
		return schemaService.generateSchemaWithRequired(ReportReasonRequest.class);
	}
}
