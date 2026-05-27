package com.course.controller.validation;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import com.course.request.AccountBankRequest;
import com.course.service.SchemaService;
import com.fasterxml.jackson.databind.JsonNode;

@RestController
@RequestMapping("/api/account-banks/schema")
public class AccountBankSchemaController {

	@Autowired
    private SchemaService schemaService;
	
	@GetMapping
    public JsonNode getAccountBankSchema() {
        return schemaService.generateSchemaWithRequired(AccountBankRequest.class);
    }
    
}
