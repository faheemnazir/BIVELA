package com.userRegistration.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class ProductResponseDTO {

    private Long id;
    private String name;
    private String description;
    private Double basePrice;
    private String categoryName;

    private String primaryImage;

    private List<ReviewResponseDTO> reviews;

    private List<ProductVariantDTO> variants;
    private List<ProductImageDTO> images;
    private Double averageRating;
    private Integer totalReviews;
}