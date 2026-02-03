package com.construo.vegetableshop.application.validation;

import com.construo.vegetableshop.application.exception.ValidationException;
import org.springframework.stereotype.Component;

@Component
public class CategoryValidator {

    public void validateCreate(final String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name cannot be null or blank");
        }
    }

    public void validateUpdateName(final String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name cannot be null or blank");
        }
    }
}
