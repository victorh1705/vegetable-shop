package com.construo.vegetableshop.api.dto.request;

import java.math.BigDecimal;

public record CreateVegetableRequest(
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        Long categoryId
) {
}
