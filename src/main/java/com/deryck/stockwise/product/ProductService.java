package com.deryck.stockwise.product;

import com.deryck.stockwise.common.BusinessException;
import com.deryck.stockwise.product.dto.CreateProductRequest;
import com.deryck.stockwise.product.dto.ProductResponse;
import com.deryck.stockwise.product.dto.UpdateProductRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class ProductService {

    private final ProductRepository productRepository;

    public ProductService(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    @Transactional
    public ProductResponse create(CreateProductRequest request) {
        String normalizedSku = request.sku().trim();
        if (productRepository.existsBySkuIgnoreCaseAndDeletedFalse(normalizedSku)) {
            throw new BusinessException(HttpStatus.CONFLICT, "SKU_ALREADY_EXISTS", "SKU already exists");
        }

        Product product = new Product();
        product.setSku(normalizedSku);
        product.setName(request.name().trim());
        product.setPrice(request.price());
        product.setActive(true);

        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional(readOnly = true)
    public Page<ProductResponse> list(String query, Pageable pageable) {
        String normalizedQuery = query == null ? "" : query.trim();
        return productRepository.search(normalizedQuery, pageable).map(ProductResponse::from);
    }

    @Transactional(readOnly = true)
    public ProductResponse getById(Long id) {
        return ProductResponse.from(requireNotDeletedEntity(id));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> listActive() {
        return productRepository.findByDeletedFalseAndActiveTrueOrderByCreatedAtDesc()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }

    @Transactional
    public ProductResponse update(Long id, UpdateProductRequest request) {
        Product product = requireNotDeletedEntity(id);

        boolean hasChanges = false;

        if (request.name() != null) {
            product.setName(request.name().trim());
            hasChanges = true;
        }

        if (request.price() != null) {
            product.setPrice(request.price());
            hasChanges = true;
        }

        if (request.active() != null) {
            product.setActive(request.active());
            hasChanges = true;
        }

        if (!hasChanges) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "NO_CHANGES", "No valid fields were provided for update");
        }

        return ProductResponse.from(productRepository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = requireNotDeletedEntity(id);
        product.setDeleted(true);
        product.setActive(false);
        productRepository.save(product);
    }

    @Transactional(readOnly = true)
    public Product requireActiveEntity(Long id) {
        Product product = requireNotDeletedEntity(id);
        if (!product.isActive()) {
            throw new BusinessException(HttpStatus.BAD_REQUEST, "PRODUCT_INACTIVE", "Product is inactive");
        }
        return product;
    }

    private Product requireNotDeletedEntity(Long id) {
        return productRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new BusinessException(HttpStatus.NOT_FOUND, "PRODUCT_NOT_FOUND", "Product not found"));
    }
}
