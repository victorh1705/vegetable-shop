package com.construo.vegetableshop.api.dto.response;

import com.construo.vegetableshop.domain.valueobject.UserRole;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String email,
        String name,
        UserRole role,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
