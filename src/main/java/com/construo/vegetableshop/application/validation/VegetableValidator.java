package com.construo.vegetableshop.application.validation;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class VegetableValidator {

    public void validateCreate(final String name, final Money price, final int stockQuantity, final Long categoryId) {
        final List<String> errors = new ArrayList<>();

        if (name == null || name.isBlank()) {
            errors.add("Name cannot be null or blank");
        }
        if (price == null) {
            errors.add("Price cannot be null");
        }
        if (stockQuantity < 0) {
            errors.add("Stock quantity cannot be negative");
        }
        if (categoryId == null) {
            errors.add("Category ID cannot be null");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    public void validateUpdatePrice(final Money price) {
        if (price == null) {
            throw new ValidationException("Price cannot be null");
        }
    }

    public void validateUpdateStockQuantity(final int stockQuantity) {
        if (stockQuantity < 0) {
            throw new ValidationException("Stock quantity cannot be negative");
        }
    }
}
