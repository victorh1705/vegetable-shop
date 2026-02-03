package com.construo.vegetableshop.api.mapper;

import com.construo.vegetableshop.api.dto.response.OrderItemResponse;
import com.construo.vegetableshop.api.dto.response.OrderResponse;
import com.construo.vegetableshop.domain.model.Order;
import com.construo.vegetableshop.domain.model.OrderItem;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
public class OrderApiMapper {

    public OrderResponse toResponse(final Order order) {
        final List<OrderItemResponse> itemResponses = order.getItems().stream()
                .map(this::toItemResponse)
                .toList();

        return new OrderResponse(
                order.getId(),
                order.getUserId(),
                itemResponses,
                order.getStatus(),
                order.getTotalPrice().getAmount(),
                order.getTotalItems(),
                order.isCancellable(),
                order.getCreatedAt(),
                order.getUpdatedAt()
        );
    }

    public OrderItemResponse toItemResponse(final OrderItem item) {
        return new OrderItemResponse(
                item.getId(),
                item.getVegetableId(),
                item.getVegetableName(),
                item.getQuantity(),
                item.getUnitPrice().getAmount(),
                item.getTotalPrice().getAmount()
        );
    }
}
