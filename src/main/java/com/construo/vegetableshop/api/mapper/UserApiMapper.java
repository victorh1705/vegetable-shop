package com.construo.vegetableshop.api.mapper;

import com.construo.vegetableshop.api.dto.response.UserResponse;
import com.construo.vegetableshop.domain.model.User;
import org.springframework.stereotype.Component;

@Component
public class UserApiMapper {

    public UserResponse toResponse(final User user) {
        return new UserResponse(
                user.getId(),
                user.getEmail(),
                user.getName(),
                user.getRole(),
                user.getCreatedAt(),
                user.getUpdatedAt()
        );
    }
}
