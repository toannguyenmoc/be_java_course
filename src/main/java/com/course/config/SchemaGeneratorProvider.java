package com.course.config;

import com.github.victools.jsonschema.generator.*;
import com.github.victools.jsonschema.module.jakarta.validation.JakartaValidationModule;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class SchemaGeneratorProvider {

    @Bean
    public SchemaGenerator schemaGenerator() {
        // Khởi tạo với preset cơ bản
        SchemaGeneratorConfigBuilder configBuilder = new SchemaGeneratorConfigBuilder(
            SchemaVersion.DRAFT_2020_12,
            OptionPreset.PLAIN_JSON
        );

        // Thêm các option cần thiết
        configBuilder.with(Option.DEFINITIONS_FOR_ALL_OBJECTS);
        configBuilder.with(Option.FLATTENED_ENUMS);
        configBuilder.with(Option.NULLABLE_FIELDS_BY_DEFAULT);
        configBuilder.with(Option.FORBIDDEN_ADDITIONAL_PROPERTIES_BY_DEFAULT);
        configBuilder.with(Option.PLAIN_DEFINITION_KEYS);

        // Thêm module đọc annotation validation
        configBuilder.with(new JakartaValidationModule());

        return new SchemaGenerator(configBuilder.build());
    }
}
