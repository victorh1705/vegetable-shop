package com.construo.vegetableshop.api.dto.response;

import java.math.BigDecimal;

public record OrderItemResponse(
        Long id,
        Long vegetableId,
        String vegetableName,
        Integer quantity,
        BigDecimal unitPrice,
        BigDecimal totalPrice
) {
}
