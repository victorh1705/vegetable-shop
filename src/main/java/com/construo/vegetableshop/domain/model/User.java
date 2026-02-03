package com.construo.vegetableshop.domain.model;

import com.construo.vegetableshop.domain.valueobject.UserRole;
import lombok.AccessLevel;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.RequiredArgsConstructor;
import lombok.ToString;

import java.time.LocalDateTime;

@Getter
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
@ToString(exclude = "passwordHash")
@RequiredArgsConstructor(access = AccessLevel.PRIVATE)
public final class User {

    @EqualsAndHashCode.Include
    private final Long id;
    private final String email;
    private final String name;
    private final String passwordHash;
    private final UserRole role;
    private final LocalDateTime createdAt;
    private final LocalDateTime updatedAt;

    public static User create(final String email, final String name, final String passwordHash, final UserRole role) {
        final var now = LocalDateTime.now();
        return new User(null, email, name, passwordHash, role, now, now);
    }

    public static User reconstitute(final Long id,
                                    final String email,
                                    final String name,
                                    final String passwordHash,
                                    final UserRole role,
                                    final LocalDateTime createdAt,
                                    final LocalDateTime updatedAt) {
        return new User(id, email, name, passwordHash, role, createdAt, updatedAt);
    }

    public User withName(final String newName) {
        return new User(id, email, newName, passwordHash, role, createdAt, LocalDateTime.now());
    }

    public User withRole(final UserRole newRole) {
        return new User(id, email, name, passwordHash, newRole, createdAt, LocalDateTime.now());
    }

    public boolean isAdmin() {
        return role == UserRole.ADMIN;
    }
}
