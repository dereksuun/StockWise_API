package com.deryck.stockwise.product;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface ProductRepository extends JpaRepository<Product, Long> {

    boolean existsBySkuIgnoreCaseAndDeletedFalse(String sku);

    Optional<Product> findByIdAndDeletedFalse(Long id);

    List<Product> findByDeletedFalseAndActiveTrueOrderByCreatedAtDesc();

    @Query("""
            select p from Product p
            where p.deleted = false
              and (
                :query is null
                or lower(p.name) like lower(concat('%', :query, '%'))
                or lower(p.sku) like lower(concat('%', :query, '%'))
              )
            """)
    Page<Product> search(@Param("query") String query, Pageable pageable);
}
