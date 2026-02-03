package com.construo.vegetableshop.api.dto.request;

public record OrderItemRequest(
        Long vegetableId,
        Integer quantity
) {
}
