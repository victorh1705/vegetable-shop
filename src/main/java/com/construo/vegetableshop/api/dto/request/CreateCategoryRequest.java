package com.construo.vegetableshop.api.dto.request;

public record CreateCategoryRequest(
        String name,
        String description
) {
}
