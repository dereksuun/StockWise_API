package com.deryck.stockwise.stock.dto;

public record StockBalanceResponse(
        Long productId,
        Long balance
) {
}
