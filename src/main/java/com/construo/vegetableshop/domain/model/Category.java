package com.construo.vegetableshop.domain.model;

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
public final class Category {

    @EqualsAndHashCode.Include
    private final Long id;
    private final String name;
    private final String description;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static Category create(final String name, final String description) {
        final var now = LocalDateTime.now();
        return new Category(null, name, description, now, now);
    }

    public static Category reconstitute(final Long id,
                                        final String name,
                                        final String description,
                                        final LocalDateTime createdAt,
                                        final LocalDateTime updatedAt) {
        return new Category(id, name, description, createdAt, updatedAt);
    }

    public Category withName(final String newName) {
        return new Category(id, newName, description, createdAt, LocalDateTime.now());
    }

    public Category withDescription(final String newDescription) {
        return new Category(id, name, newDescription, createdAt, LocalDateTime.now());
    }
}
