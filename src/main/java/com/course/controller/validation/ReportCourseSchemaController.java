package com.course.controller.validation;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.ReportCourseRequest;
import com.course.service.SchemaService;
import com.fasterxml.jackson.databind.JsonNode;

import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/report-courses/schema")
@RequiredArgsConstructor
public class ReportCourseSchemaController {

	private final SchemaService schemaService;

	@GetMapping
	public JsonNode getReportCourseSchema() {
		return schemaService.generateSchemaWithRequired(ReportCourseRequest.class);
	}
}
