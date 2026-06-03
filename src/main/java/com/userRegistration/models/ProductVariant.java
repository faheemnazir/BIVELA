package com.userRegistration.models;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
@EqualsAndHashCode(onlyExplicitlyIncluded = true)
public class ProductVariant {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @EqualsAndHashCode.Include
    private Long id;

    private String sku;

    private String size;
    private String color;
    private Double discountPrice;

    private Double price;
    private Integer stock;

    @ManyToOne
    @JoinColumn(name = "product_id")
    @JsonIgnoreProperties({"variants", "images", "reviews"})
    private Product product;

    public Double getEffectivePrice() {
        if (discountPrice != null && discountPrice > 0) return discountPrice;
        return price != null ? price : 0.0;
    }
}