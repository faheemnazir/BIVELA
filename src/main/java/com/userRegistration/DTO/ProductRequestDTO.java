package com.userRegistration.DTO;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.userRegistration.models.Review;
import lombok.*;

import java.util.List;

@JsonIgnoreProperties(ignoreUnknown = true)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ProductRequestDTO {
    private String name;
    private String description;
    private Double basePrice;
    private Long categoryId;
    private String categoryName;
    private List<ProductVariantDTO> variants;
    private List<Review> reviews;
}