package com.construo.vegetableshop.domain.exception;

public class EntityNotFoundException extends DomainException {

    public EntityNotFoundException(final String entityName, final Object id) {
        super(String.format("%s with id '%s' not found", entityName, id));
    }

    public EntityNotFoundException(final String message) {
        super(message);
    }
}
