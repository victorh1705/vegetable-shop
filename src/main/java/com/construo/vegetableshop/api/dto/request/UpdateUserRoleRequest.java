package com.construo.vegetableshop.api.dto.request;

import com.construo.vegetableshop.domain.valueobject.UserRole;

public record UpdateUserRoleRequest(
        UserRole role
) {
}
