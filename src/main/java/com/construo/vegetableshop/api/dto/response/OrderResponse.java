package com.construo.vegetableshop.api.dto.response;

import com.construo.vegetableshop.domain.valueobject.OrderStatus;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public record OrderResponse(
        Long id,
        Long userId,
        List<OrderItemResponse> items,
        OrderStatus status,
        BigDecimal totalPrice,
        int totalItems,
        boolean cancellable,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
