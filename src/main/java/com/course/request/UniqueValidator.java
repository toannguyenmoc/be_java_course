package com.course.request;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.context.ApplicationContext;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Component;
import lombok.RequiredArgsConstructor;

import java.lang.reflect.Method;

@Component
@RequiredArgsConstructor
public class UniqueValidator implements ConstraintValidator<Unique, Object> {

    private final ApplicationContext applicationContext;
    private String fieldName;
    private Class<?> entity;
    private String message;
    private String idField;

    @Override
    public void initialize(Unique constraintAnnotation) {
        this.fieldName = constraintAnnotation.fieldName();
        this.entity = constraintAnnotation.entity();
        this.message = constraintAnnotation.message();
        this.idField = constraintAnnotation.idField();
    }

    @Override
    public boolean isValid(Object value, ConstraintValidatorContext context) {
        if (value == null) return true; // Không check null

        try {
            // Lấy repository từ entity (theo tên convention: EntityNameRepository)
            String repoBeanName = entity.getSimpleName() + "Repository";
            repoBeanName = Character.toLowerCase(repoBeanName.charAt(0)) + repoBeanName.substring(1);

            @SuppressWarnings("unchecked")
            JpaRepository<Object, Long> repository = (JpaRepository<Object, Long>) applicationContext.getBean(repoBeanName);

            // Lấy giá trị ID nếu có (update)
            Long idValue = null;
            try {
                Method getId = value.getClass().getMethod("get" + capitalize(idField));
                Object idObj = getId.invoke(value);
                if (idObj != null) {
                    idValue = Long.valueOf(idObj.toString());
                }
            } catch (NoSuchMethodException ignored) {}

            // Tạo tên method existsBy<Field> hoặc existsBy<Field>AndIdNot
            String methodName = "existsBy" + capitalize(fieldName);
            Method method;

            if (idValue != null) {
                // Kiểm tra update: tồn tại cùng giá trị nhưng khác ID
                methodName += "And" + capitalize(idField) + "Not";
                method = repository.getClass().getMethod(methodName, value.getClass(), idValue.getClass());
                boolean exists = (boolean) method.invoke(repository, value, idValue);
                if (exists) return buildViolation(context);
            } else {
                // Kiểm tra create: tồn tại cùng giá trị
                method = repository.getClass().getMethod(methodName, value.getClass());
                boolean exists = (boolean) method.invoke(repository, value);
                if (exists) return buildViolation(context);
            }

            return true;
        } catch (Exception e) {
            throw new RuntimeException("Validation failed: " + e.getMessage(), e);
        }
    }

    private boolean buildViolation(ConstraintValidatorContext context) {
        context.disableDefaultConstraintViolation();
        context.buildConstraintViolationWithTemplate(message)
               .addConstraintViolation();
        return false;
    }

    private String capitalize(String str) {
        if (str == null || str.isEmpty()) return str;
        return Character.toUpperCase(str.charAt(0)) + str.substring(1);
    }
}
