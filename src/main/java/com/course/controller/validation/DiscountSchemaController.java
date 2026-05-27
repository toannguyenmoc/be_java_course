package com.course.controller.validation;

import com.course.request.DiscountDefaultRequest;
import com.course.request.DiscountRequest;
import com.course.service.SchemaService;
import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/discounts/schema")
@RequiredArgsConstructor
public class DiscountSchemaController {

    private final SchemaService schemaService;

    @GetMapping("/bulk")
    public JsonNode getBulkDiscountSchema() {
        return schemaService.generateArraySchemaWithRequired(DiscountRequest.class);
    }
    
    @GetMapping()
    public JsonNode getDefaultDiscountSchema() {
        return schemaService.generateSchemaWithRequired(DiscountDefaultRequest.class);
    }

}
