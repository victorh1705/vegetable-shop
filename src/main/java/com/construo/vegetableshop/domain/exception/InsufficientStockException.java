package com.construo.vegetableshop.domain.exception;

public class InsufficientStockException extends DomainException {

    public InsufficientStockException(final String vegetableName, final int requested, final int available) {
        super(String.format("Insufficient stock for '%s': requested %d, available %d",
                vegetableName, requested, available));
    }
}
