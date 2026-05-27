package com.course.service;

import com.course.request.Unique;
import com.course.validation.SlugValidator;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.github.victools.jsonschema.generator.SchemaGenerator;
import jakarta.validation.constraints.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.lang.reflect.Field;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class SchemaService {

	private final SchemaGenerator generator;
	private final ObjectMapper mapper = new ObjectMapper();
	private final SlugValidator slugValidator;

	public JsonNode generateSchemaWithRequired(Class<?> dtoClass) {
		JsonNode rawSchema = generator.generateSchema(dtoClass);
		return enrichSchemaWithValidation(rawSchema, dtoClass);
	}

	public JsonNode generateArraySchemaWithRequired(Class<?> dtoClass) {
		// Tạo schema cho từng item
		JsonNode itemSchema = generateSchemaWithRequired(dtoClass);

		// Tạo schema gốc kiểu array
		ObjectNode arraySchema = mapper.createObjectNode();
		arraySchema.put("$schema", "https://json-schema.org/draft/2020-12/schema");
		arraySchema.put("$id", dtoClass.getSimpleName() + "Bulk");
		arraySchema.put("type", "array");

		// Nếu itemSchema có $defs → copy lên gốc
		JsonNode defsNode = itemSchema.get("$defs");
		if (defsNode != null && defsNode.isObject()) {
			arraySchema.set("$defs", defsNode);
			((ObjectNode) itemSchema).remove("$defs");
		}

		// Nếu itemSchema có $schema → xóa để tránh Ajv reset scope
		if (itemSchema.has("$schema")) {
			((ObjectNode) itemSchema).remove("$schema");
		}

		arraySchema.set("items", itemSchema);
		return arraySchema;
	}

	private JsonNode enrichSchemaWithValidation(JsonNode schema, Class<?> clazz) {
		if (schema == null || !schema.has("properties"))
			return schema;

		ObjectNode schemaObject = (ObjectNode) schema;
		ObjectNode properties = (ObjectNode) schemaObject.get("properties");
		List<String> requiredFields = new ArrayList<>();

		for (Field field : clazz.getDeclaredFields()) {
			String fieldName = field.getName();
			ObjectNode propertySchema = properties.has(fieldName) ? (ObjectNode) properties.get(fieldName)
					: mapper.createObjectNode();

			ObjectNode errorMessages = mapper.createObjectNode();

			// Gán type nếu thiếu
			if (!propertySchema.has("type")) {
				if (Number.class.isAssignableFrom(field.getType()) || field.getType().isPrimitive()) {
					propertySchema.put("type", "number");
				} else if (String.class.isAssignableFrom(field.getType())) {
					propertySchema.put("type", "string");
				} else if (List.class.isAssignableFrom(field.getType())) {
					propertySchema.put("type", "array");
				} else {
					propertySchema.put("type", "object");
				}
			}

			// Validation annotations
			if (field.isAnnotationPresent(NotNull.class)) {
				NotNull ann = field.getAnnotation(NotNull.class);
				requiredFields.add(fieldName);
				errorMessages.put("required", ann.message());
			}

			if (field.isAnnotationPresent(NotBlank.class)) {
				NotBlank ann = field.getAnnotation(NotBlank.class);
				requiredFields.add(fieldName);
				propertySchema.put("minLength", 1);
				errorMessages.put("required", ann.message());
				errorMessages.put("minLength", ann.message());
			}

			if (field.isAnnotationPresent(Size.class)) {
				Size ann = field.getAnnotation(Size.class);
				if (ann.min() > 0) {
					propertySchema.put("minLength", ann.min());
					errorMessages.put("minLength", ann.message());
				}
				if (ann.max() < Integer.MAX_VALUE) {
					propertySchema.put("maxLength", ann.max());
					errorMessages.put("maxLength", ann.message());
				}
			}

			if (field.isAnnotationPresent(Min.class)) {
				Min ann = field.getAnnotation(Min.class);
				propertySchema.put("minimum", ann.value());
				errorMessages.put("minimum", ann.message());
			}

			if (field.isAnnotationPresent(Max.class)) {
				Max ann = field.getAnnotation(Max.class);
				propertySchema.put("maximum", ann.value());
				errorMessages.put("maximum", ann.message());
			}

			if (field.isAnnotationPresent(Positive.class)) {
				Positive ann = field.getAnnotation(Positive.class);
				propertySchema.put("minimum", 1);
				errorMessages.put("minimum", ann.message());
			}

			if (field.isAnnotationPresent(PositiveOrZero.class)) {
				PositiveOrZero ann = field.getAnnotation(PositiveOrZero.class);
				propertySchema.put("minimum", 0);
				errorMessages.put("minimum", ann.message());
			}

			if (field.isAnnotationPresent(Unique.class)) {
				Unique ann = field.getAnnotation(Unique.class);
				propertySchema.put("x-unique-check", true);
				propertySchema.put("x-unique-entity", ann.entity().getSimpleName());
				propertySchema.put("x-unique-field", ann.fieldName());

				ObjectNode uniqueErrors = mapper.createObjectNode();
				uniqueErrors.put("unique", ann.message());
				if (propertySchema.has("errorMessage")) {
					((ObjectNode) propertySchema.get("errorMessage")).setAll(uniqueErrors);
				} else {
					propertySchema.set("errorMessage", uniqueErrors);
				}
			}

			// Slug field logic
			if (fieldName.equalsIgnoreCase("slug")) {
				propertySchema.put("description", "Slug must be unique. Checked via backend.");
				propertySchema.put("x-slug-check", true);
				propertySchema.put("x-slug-check-type", detectSlugType(clazz));
				propertySchema.put("minLength", 1);

				ObjectNode slugErrors = mapper.createObjectNode();
				slugErrors.put("required", "Slug is required");
				slugErrors.put("minLength", "Slug cannot be empty");
				slugErrors.put("pattern", "Slug must contain only lowercase letters, numbers, and hyphens");

				if (propertySchema.has("errorMessage")) {
					((ObjectNode) propertySchema.get("errorMessage")).setAll(slugErrors);
				} else {
					propertySchema.set("errorMessage", slugErrors);
				}

				if (!requiredFields.contains(fieldName)) {
					requiredFields.add(fieldName);
				}
			}

			if (!errorMessages.isEmpty()) {
				propertySchema.set("errorMessage", errorMessages);
			}

			properties.set(fieldName, propertySchema);
		}

		if (!requiredFields.isEmpty()) {
			ArrayNode requiredArray = mapper.createArrayNode();
			requiredFields.forEach(requiredArray::add);
			schemaObject.set("required", requiredArray);
		}

		schemaObject.put("additionalProperties", false);
		return schemaObject;
	}

	private String detectSlugType(Class<?> clazz) {
		String name = clazz.getSimpleName().toLowerCase();
		if (name.contains("course"))
			return "course";
		if (name.contains("category"))
			return "category";
		if (name.contains("lesson"))
			return "lesson";
		return "generic";
	}

	/**
	 * API tiện ích cho controller gọi để check realtime
	 */
	public boolean validateSlugRealtime(String slug, String type, Integer parentId) {
		if (slug == null || slug.trim().isEmpty())
			return false;

		return switch (type) {
		case "course" -> slugValidator.isCourseSlugAvailable(slug.trim(), parentId);
		case "category" -> slugValidator.isCategorySlugAvailable(slug.trim());
		// case "lesson" -> slugValidator.isLessonSlugAvailable(...);
		default -> false;
		};
	}

}
