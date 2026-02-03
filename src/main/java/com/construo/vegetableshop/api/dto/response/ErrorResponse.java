package com.construo.vegetableshop.api.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ErrorResponse(
        int status,
        String error,
        List<String> messages,
        String path,
        LocalDateTime timestamp
) {
}
