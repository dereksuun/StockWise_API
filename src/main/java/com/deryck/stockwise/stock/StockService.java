package com.deryck.stockwise.stock;

import com.deryck.stockwise.common.BusinessException;
import com.deryck.stockwise.product.Product;
import com.deryck.stockwise.product.ProductService;
import com.deryck.stockwise.stock.dto.StockBalanceResponse;
import com.deryck.stockwise.stock.dto.StockInRequest;
import com.deryck.stockwise.stock.dto.StockMovementResponse;
import com.deryck.stockwise.stock.dto.StockOutRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class StockService {

    private final StockMovementRepository stockMovementRepository;
    private final ProductService productService;

    public StockService(StockMovementRepository stockMovementRepository, ProductService productService) {
        this.stockMovementRepository = stockMovementRepository;
        this.productService = productService;
    }

    @Transactional
    public StockMovementResponse addStock(StockInRequest request) {
        StockMovement movement = addStock(request.productId(), request.quantity(), request.reason());
        return StockMovementResponse.from(movement);
    }

    @Transactional
    public StockMovementResponse removeStock(StockOutRequest request) {
        StockMovement movement = removeStock(request.productId(), request.quantity(), request.reason());
        return StockMovementResponse.from(movement);
    }

    @Transactional
    public StockMovement addStock(Long productId, int quantity, String reason) {
        Product product = productService.requireActiveEntity(productId);

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(StockMovementType.IN);
        movement.setQuantity(quantity);
        movement.setReason(normalizeReason(reason, "MANUAL_IN"));

        return stockMovementRepository.save(movement);
    }

    @Transactional
    public StockMovement removeStock(Long productId, int quantity, String reason) {
        Product product = productService.requireActiveEntity(productId);

        long currentBalance = currentBalance(productId);
        if (currentBalance < quantity) {
            throw new BusinessException(
                    HttpStatus.BAD_REQUEST,
                    "INSUFFICIENT_STOCK",
                    "Insufficient stock for product %d. Current balance is %d".formatted(productId, currentBalance)
            );
        }

        StockMovement movement = new StockMovement();
        movement.setProduct(product);
        movement.setType(StockMovementType.OUT);
        movement.setQuantity(quantity);
        movement.setReason(normalizeReason(reason, "MANUAL_OUT"));

        return stockMovementRepository.save(movement);
    }

    @Transactional(readOnly = true)
    public StockBalanceResponse getBalance(Long productId) {
        productService.requireActiveEntity(productId);
        return new StockBalanceResponse(productId, currentBalance(productId));
    }

    @Transactional(readOnly = true)
    public Page<StockMovementResponse> listMovements(Long productId, Pageable pageable) {
        if (productId != null) {
            productService.requireActiveEntity(productId);
        }
        return stockMovementRepository.search(productId, pageable).map(StockMovementResponse::from);
    }

    private long currentBalance(Long productId) {
        Long balance = stockMovementRepository.getBalanceByProductId(productId);
        return balance == null ? 0 : balance;
    }

    private String normalizeReason(String reason, String fallback) {
        if (reason == null || reason.isBlank()) {
            return fallback;
        }
        return reason.trim();
    }
}
