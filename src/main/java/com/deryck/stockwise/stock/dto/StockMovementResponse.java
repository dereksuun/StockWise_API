package com.deryck.stockwise.stock.dto;

import com.deryck.stockwise.stock.StockMovement;
import com.deryck.stockwise.stock.StockMovementType;

import java.time.Instant;

public record StockMovementResponse(
        Long id,
        Long productId,
        StockMovementType type,
        int quantity,
        String reason,
        Instant createdAt
) {

    public static StockMovementResponse from(StockMovement movement) {
        return new StockMovementResponse(
                movement.getId(),
                movement.getProduct().getId(),
                movement.getType(),
                movement.getQuantity(),
                movement.getReason(),
                movement.getCreatedAt()
        );
    }
}
