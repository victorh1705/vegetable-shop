package com.construo.vegetableshop.infrastructure.persistence.mapper;

import com.construo.vegetableshop.domain.model.Vegetable;
import com.construo.vegetableshop.domain.valueobject.Money;
import com.construo.vegetableshop.infrastructure.persistence.entity.CategoryEntity;
import com.construo.vegetableshop.infrastructure.persistence.entity.VegetableEntity;
import org.springframework.stereotype.Component;

@Component
public class VegetableMapper {

    public Vegetable toDomain(final VegetableEntity entity) {
        if (entity == null) {
            return null;
        }
        return Vegetable.reconstitute(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                Money.of(entity.getPrice()),
                entity.getStockQuantity(),
                entity.getCategory().getId(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public VegetableEntity toEntity(final Vegetable domain, final CategoryEntity category) {
        if (domain == null) {
            return null;
        }
        return VegetableEntity.builder()
                .id(domain.getId())
                .name(domain.getName())
                .description(domain.getDescription())
                .price(domain.getPrice().getAmount())
                .stockQuantity(domain.getStockQuantity())
                .category(category)
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();
    }
}
