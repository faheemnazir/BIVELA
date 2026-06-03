package com.userRegistration.DTO;



import lombok.Data;
import java.util.List;

@Data
public class OrderRequestDTO {
    private List<ItemRequest> items;
    private String shippingAddress;
    private String city;
    private String state;
    private String zipCode;
    private Double latitude;
    private Double longitude;

    @Data
    public static class ItemRequest {
        private Long variantId;
        private Integer quantity;
    }
}