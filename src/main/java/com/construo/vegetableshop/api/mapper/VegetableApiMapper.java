package com.construo.vegetableshop.api.mapper;

import com.construo.vegetableshop.api.dto.response.VegetableResponse;
import com.construo.vegetableshop.domain.model.Vegetable;
import org.springframework.stereotype.Component;

@Component
public class VegetableApiMapper {

    public VegetableResponse toResponse(final Vegetable vegetable) {
        return new VegetableResponse(
                vegetable.getId(),
                vegetable.getName(),
                vegetable.getDescription(),
                vegetable.getPrice().getAmount(),
                vegetable.getStockQuantity(),
                vegetable.getCategoryId(),
                vegetable.isInStock(),
                vegetable.getCreatedAt(),
                vegetable.getUpdatedAt()
        );
    }
}
