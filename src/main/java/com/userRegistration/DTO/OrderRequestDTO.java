package com.userRegistration.DTO;



import lombok.Data;
import java.util.List;

@Data
public class OrderRequestDTO {
    private List<ItemRequest> items;

    @Data
    public static class ItemRequest {
        private Long variantId;
        private Integer quantity;
    }
}