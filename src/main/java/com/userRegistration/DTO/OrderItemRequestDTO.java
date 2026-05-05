package com.userRegistration.DTO;

import lombok.Data;

@Data
public class OrderItemRequestDTO {
    private Long variantId;
    private Integer quantity;
}