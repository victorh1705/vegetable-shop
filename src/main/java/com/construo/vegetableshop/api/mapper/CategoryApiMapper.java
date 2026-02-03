package com.construo.vegetableshop.api.mapper;

import com.construo.vegetableshop.api.dto.response.CategoryResponse;
import com.construo.vegetableshop.domain.model.Category;
import org.springframework.stereotype.Component;

@Component
public class CategoryApiMapper {

    public CategoryResponse toResponse(final Category category) {
        return new CategoryResponse(
                category.getId(),
                category.getName(),
                category.getDescription(),
                category.getCreatedAt(),
                category.getUpdatedAt()
        );
    }
}
