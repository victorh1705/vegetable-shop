package com.construo.vegetableshop.api.dto.request;

import com.construo.vegetableshop.domain.valueobject.UserRole;

public record CreateUserRequest(
        String email,
        String name,
        String password,
        UserRole role
) {
}
