package com.userRegistration.repositories;

import com.userRegistration.models.ProductImage;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;
@Repository
public interface ProductImageRepository extends JpaRepository<ProductImage, Long> {

    // Get all images of a product
    List<ProductImage> findByProductId(Long productId);

    // Get primary image of a product (main iamge)
    Optional<ProductImage> findByProductIdAndIsPrimaryTrue(Long productId);

    // Get all primary images (useful ehrn to list images)
    List<ProductImage> findByIsPrimaryTrue();

    // Delete images of a product (used when updating product then upfate the image also)
    void deleteByProductId(Long productId);
}