package com.construo.vegetableshop.domain.model;

import com.construo.vegetableshop.domain.valueobject.Money;
import com.construo.vegetableshop.domain.valueobject.OrderStatus;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Order {

    @EqualsAndHashCode.Include
    private final Long id;
    private final Long userId;
    private final List<OrderItem> items;
    private final OrderStatus status;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static Order create(final Long userId, final List<OrderItem> items) {
        final var now = LocalDateTime.now();
        return new Order(null, userId, new ArrayList<>(items), OrderStatus.PENDING, now, now);
    }

    public static Order reconstitute(final Long id,
                                     final Long userId,
                                     final List<OrderItem> items,
                                     final OrderStatus status,
                                     final LocalDateTime createdAt,
                                     final LocalDateTime updatedAt) {
        return new Order(id, userId, new ArrayList<>(items), status, createdAt, updatedAt);
    }

    public List<OrderItem> getItems() {
        return Collections.unmodifiableList(items);
    }

    public Order confirm() {
        validateStatusTransition(OrderStatus.CONFIRMED);
        return new Order(id, userId, items, OrderStatus.CONFIRMED, createdAt, LocalDateTime.now());
    }

    public Order process() {
        validateStatusTransition(OrderStatus.PROCESSING);
        return new Order(id, userId, items, OrderStatus.PROCESSING, createdAt, LocalDateTime.now());
    }

    public Order ship() {
        validateStatusTransition(OrderStatus.SHIPPED);
        return new Order(id, userId, items, OrderStatus.SHIPPED, createdAt, LocalDateTime.now());
    }

    public Order deliver() {
        validateStatusTransition(OrderStatus.DELIVERED);
        return new Order(id, userId, items, OrderStatus.DELIVERED, createdAt, LocalDateTime.now());
    }

    public Order cancel() {
        if (status == OrderStatus.SHIPPED || status == OrderStatus.DELIVERED) {
            throw new IllegalStateException("Cannot cancel an order that has been shipped or delivered");
        }
        return new Order(id, userId, items, OrderStatus.CANCELLED, createdAt, LocalDateTime.now());
    }

    private void validateStatusTransition(final OrderStatus newStatus) {
        final var validTransition = switch (status) {
            case PENDING -> newStatus == OrderStatus.CONFIRMED || newStatus == OrderStatus.CANCELLED;
            case CONFIRMED -> newStatus == OrderStatus.PROCESSING || newStatus == OrderStatus.CANCELLED;
            case PROCESSING -> newStatus == OrderStatus.SHIPPED || newStatus == OrderStatus.CANCELLED;
            case SHIPPED -> newStatus == OrderStatus.DELIVERED;
            case DELIVERED, CANCELLED -> false;
        };

        if (!validTransition) {
            throw new IllegalStateException(
                    String.format("Cannot transition from %s to %s", status, newStatus));
        }
    }

    public Money getTotalPrice() {
        return items.stream()
                .map(OrderItem::getTotalPrice)
                .reduce(Money.zero(), Money::add);
    }

    public int getTotalItems() {
        return items.stream()
                .mapToInt(OrderItem::getQuantity)
                .sum();
    }

    public boolean isCancellable() {
        return status != OrderStatus.SHIPPED && status != OrderStatus.DELIVERED && status != OrderStatus.CANCELLED;
    }
}
