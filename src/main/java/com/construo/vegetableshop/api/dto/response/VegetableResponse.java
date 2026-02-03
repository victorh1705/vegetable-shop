package com.construo.vegetableshop.api.dto.response;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public record VegetableResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        Integer stockQuantity,
        Long categoryId,
        boolean inStock,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
