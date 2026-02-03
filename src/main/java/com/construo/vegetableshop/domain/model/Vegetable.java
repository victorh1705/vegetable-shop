package com.construo.vegetableshop.domain.model;

import com.construo.vegetableshop.domain.exception.InsufficientStockException;
import com.construo.vegetableshop.domain.valueobject.Money;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class Vegetable {

    @EqualsAndHashCode.Include
    private final Long id;
    private final String name;
    private final String description;
    private final Money price;
    private final int stockQuantity;
    private final Long categoryId;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static Vegetable create(final String name,
                                   final String description,
                                   final Money price,
                                   final int stockQuantity,
                                   final Long categoryId) {
        final var now = LocalDateTime.now();
        return new Vegetable(null, name, description, price, stockQuantity, categoryId, now, now);
    }

    public static Vegetable reconstitute(final Long id,
                                         final String name,
                                         final String description,
                                         final Money price,
                                         final int stockQuantity,
                                         final Long categoryId,
                                         final LocalDateTime createdAt,
                                         final LocalDateTime updatedAt) {
        return new Vegetable(id, name, description, price, stockQuantity, categoryId, createdAt, updatedAt);
    }

    public Vegetable withPrice(final Money newPrice) {
        return new Vegetable(id, name, description, newPrice, stockQuantity, categoryId, createdAt, LocalDateTime.now());
    }

    public Vegetable withStockQuantity(final int newQuantity) {
        return new Vegetable(id, name, description, price, newQuantity, categoryId, createdAt, LocalDateTime.now());
    }

    public Vegetable decreaseStock(final int quantity) {
        if (quantity > stockQuantity) {
            throw new InsufficientStockException(name, quantity, stockQuantity);
        }
        return withStockQuantity(stockQuantity - quantity);
    }

    public Vegetable increaseStock(final int quantity) {
        return withStockQuantity(stockQuantity + quantity);
    }

    public boolean isInStock() {
        return stockQuantity > 0;
    }

    public boolean hasEnoughStock(final int quantity) {
        return stockQuantity >= quantity;
    }
}
