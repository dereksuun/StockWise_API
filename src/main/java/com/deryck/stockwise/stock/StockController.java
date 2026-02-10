package com.deryck.stockwise.stock;

import com.deryck.stockwise.common.PageResponse;
import com.deryck.stockwise.stock.dto.StockBalanceResponse;
import com.deryck.stockwise.stock.dto.StockInRequest;
import com.deryck.stockwise.stock.dto.StockMovementResponse;
import com.deryck.stockwise.stock.dto.StockOutRequest;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/stock")
public class StockController {

    private final StockService stockService;

    public StockController(StockService stockService) {
        this.stockService = stockService;
    }

    @PostMapping("/in")
    public StockMovementResponse stockIn(@Valid @RequestBody StockInRequest request) {
        return stockService.addStock(request);
    }

    @PostMapping("/out")
    public StockMovementResponse stockOut(@Valid @RequestBody StockOutRequest request) {
        return stockService.removeStock(request);
    }

    @GetMapping("/balance/{productId}")
    public StockBalanceResponse balance(@PathVariable Long productId) {
        return stockService.getBalance(productId);
    }

    @GetMapping("/movements")
    public PageResponse<StockMovementResponse> movements(
            @RequestParam(required = false) Long productId,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"));
        return PageResponse.from(stockService.listMovements(productId, pageable));
    }
}
