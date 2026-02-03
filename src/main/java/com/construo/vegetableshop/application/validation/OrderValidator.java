package com.construo.vegetableshop.application.validation;

import com.construo.vegetableshop.application.exception.ValidationException;
import com.construo.vegetableshop.domain.model.OrderItem;
import com.construo.vegetableshop.domain.valueobject.Money;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class OrderValidator {

    public void validateCreate(final Long userId, final List<OrderItem> items) {
        final List<String> errors = new ArrayList<>();

        if (userId == null) {
            errors.add("User ID cannot be null");
        }
        if (items == null || items.isEmpty()) {
            errors.add("Order must have at least one item");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    public void validateOrderItem(final Long vegetableId, final String vegetableName, final int quantity, final Money unitPrice) {
        final List<String> errors = new ArrayList<>();

        if (vegetableId == null) {
            errors.add("Vegetable ID cannot be null");
        }
        if (vegetableName == null || vegetableName.isBlank()) {
            errors.add("Vegetable name cannot be null or blank");
        }
        if (quantity <= 0) {
            errors.add("Quantity must be positive");
        }
        if (unitPrice == null) {
            errors.add("Unit price cannot be null");
        }

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }
}
