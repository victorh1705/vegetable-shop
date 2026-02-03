package com.construo.vegetableshop.infrastructure.persistence.mapper;

import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.model.OrderItem;
import com.construo.vegetableshop.domain.valueobject.Money;
import com.construo.vegetableshop.infrastructure.persistence.entity.OrderEntity;
import com.construo.vegetableshop.infrastructure.persistence.entity.OrderItemEntity;
import com.construo.vegetableshop.infrastructure.persistence.entity.UserEntity;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderMapper {

    public Order toDomain(final OrderEntity entity) {
        if (entity == null) {
            return null;
        }
        final var items = entity.getItems().stream()
                .map(this::toOrderItemDomain)
                .toList();

        return Order.reconstitute(
                entity.getId(),
                entity.getUser().getId(),
                items,
                entity.getStatus(),
                entity.getCreatedAt(),
                entity.getUpdatedAt()
        );
    }

    public OrderEntity toEntity(final Order domain, final UserEntity user) {
        if (domain == null) {
            return null;
        }
        final var entity = OrderEntity.builder()
                .id(domain.getId())
                .user(user)
                .status(domain.getStatus())
                .createdAt(domain.getCreatedAt())
                .updatedAt(domain.getUpdatedAt())
                .build();

        domain.getItems().forEach(item -> entity.addItem(toOrderItemEntity(item)));

        return entity;
    }

    private OrderItem toOrderItemDomain(final OrderItemEntity entity) {
        return OrderItem.reconstitute(
                entity.getId(),
                entity.getVegetableId(),
                entity.getVegetableName(),
                entity.getQuantity(),
                Money.of(entity.getUnitPrice())
        );
    }

    private OrderItemEntity toOrderItemEntity(final OrderItem domain) {
        return OrderItemEntity.builder()
                .id(domain.getId())
                .vegetableId(domain.getVegetableId())
                .vegetableName(domain.getVegetableName())
                .quantity(domain.getQuantity())
                .unitPrice(domain.getUnitPrice().getAmount())
                .build();
    }
}
