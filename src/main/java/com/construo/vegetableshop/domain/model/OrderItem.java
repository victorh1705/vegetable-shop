package com.construo.vegetableshop.domain.model;

import com.construo.vegetableshop.domain.valueobject.Money;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class OrderItem {

    @EqualsAndHashCode.Include
    private final Long id;
    private final Long vegetableId;
    private final String vegetableName;
    private final int quantity;
    private final Money unitPrice;

    public static OrderItem create(final Long vegetableId,
                                   final String vegetableName,
                                   final int quantity,
                                   final Money unitPrice) {
        return new OrderItem(null, vegetableId, vegetableName, quantity, unitPrice);
    }

    public static OrderItem reconstitute(final Long id,
                                         final Long vegetableId,
                                         final String vegetableName,
                                         final int quantity,
                                         final Money unitPrice) {
        return new OrderItem(id, vegetableId, vegetableName, quantity, unitPrice);
    }

    public Money getTotalPrice() {
        return unitPrice.multiply(quantity);
    }
}
