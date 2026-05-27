package com.course.controller.validation;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import com.course.request.CertificateTypeRequest;
import com.course.service.SchemaService;
import lombok.RequiredArgsConstructor;

@RestController
@RequestMapping("/api/certificateTypes/schema")
@RequiredArgsConstructor
public class CertificateTypeSchemaController {
	private final SchemaService schemaService;

	@GetMapping
	public ResponseEntity<?> getSchema() {
		return ResponseEntity.ok(schemaService.generateSchemaWithRequired(CertificateTypeRequest.class));
	}

}
