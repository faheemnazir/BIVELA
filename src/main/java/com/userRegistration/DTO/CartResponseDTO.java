package com.userRegistration.DTO;

import lombok.Builder;
import lombok.Data;

import java.util.List;

@Data
@Builder
public class CartResponseDTO {
    private List<CartItemDTO> items;
    private Double totalPrice;

    @Data @Builder
    public static class CartItemDTO {
        private Long cartItemId;
        private Long variantId;
        private String productName;
        private String details;
        private Double price;
        private Integer quantity;
    }
}
