package com.userRegistration.DTO;

import lombok.Data;

@Data
public class CartRequestDTO {
    private Long variantId;
    private Integer quantity;
}