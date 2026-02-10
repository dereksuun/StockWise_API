package com.deryck.stockwise.product.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;

public record UpdateProductRequest(
        @Size(max = 255) String name,
        @DecimalMin(value = "0.01") BigDecimal price,
        Boolean active
) {
}
