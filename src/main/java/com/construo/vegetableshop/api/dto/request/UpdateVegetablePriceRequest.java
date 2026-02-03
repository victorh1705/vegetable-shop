package com.construo.vegetableshop.api.dto.request;

import java.math.BigDecimal;

public record UpdateVegetablePriceRequest(
        BigDecimal price
) {
}
