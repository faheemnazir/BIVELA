package com.userRegistration.repositories;

import com.userRegistration.models.ProductVariant;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductVariantRepository extends JpaRepository<ProductVariant, Long> {

    // Get all variants of a product
    List<ProductVariant> findByProductId(Long productId);

    // Find by SKU (important for real systems)
    Optional<ProductVariant> findBySku(String sku);

    // In-stock variants
    List<ProductVariant> findByStockGreaterThan(Integer stock);

}