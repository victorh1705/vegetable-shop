package com.construo.vegetableshop.application.validation;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.domain.valueobject.UserRole;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class UserValidator {

    public void validateCreate(final String email, final String name, final String passwordHash, final UserRole role) {
        final List<String> errors = new ArrayList<>();

        if (email == null || email.isBlank()) {
            errors.add("Email cannot be null or blank");
        }
        if (name == null || name.isBlank()) {
            errors.add("Name cannot be null or blank");
        }
        if (passwordHash == null || passwordHash.isBlank()) {
            errors.add("Password hash cannot be null or blank");
        }
        if (role == null) {
            errors.add("Role cannot be null");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    public void validateUpdateName(final String name) {
        if (name == null || name.isBlank()) {
            throw new ValidationException("Name cannot be null or blank");
        }
    }

    public void validateUpdateRole(final UserRole role) {
        if (role == null) {
            throw new ValidationException("Role cannot be null");
        }
    }
}
