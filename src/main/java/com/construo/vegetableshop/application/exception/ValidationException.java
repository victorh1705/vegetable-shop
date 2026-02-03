package com.construo.vegetableshop.application.exception;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ValidationException extends RuntimeException {

    private final List<String> errors;

    public ValidationException(final String error) {
        super(error);
        this.errors = List.of(error);
    }

    public ValidationException(final List<String> errors) {
        super(String.join("; ", errors));
        this.errors = new ArrayList<>(errors);
    }

    public List<String> getErrors() {
        return Collections.unmodifiableList(errors);
    }

    public boolean hasMultipleErrors() {
        return errors.size() > 1;
    }
}
