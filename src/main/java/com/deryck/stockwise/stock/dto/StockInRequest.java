package com.deryck.stockwise.stock.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StockInRequest(
        @NotNull @Positive Long productId,
        @NotNull @Positive Integer quantity,
        @Size(max = 255) String reason
) {
}
