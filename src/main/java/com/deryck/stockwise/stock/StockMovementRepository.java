package com.deryck.stockwise.stock;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StockMovementRepository extends JpaRepository<StockMovement, Long> {

    @Query("""
            select coalesce(sum(case when sm.type = com.deryck.stockwise.stock.StockMovementType.IN then sm.quantity else -sm.quantity end), 0)
            from StockMovement sm
            where sm.product.id = :productId
            """)
    Long getBalanceByProductId(@Param("productId") Long productId);

    @Query("""
            select sm from StockMovement sm
            where (:productId is null or sm.product.id = :productId)
            """)
    Page<StockMovement> search(@Param("productId") Long productId, Pageable pageable);
}
