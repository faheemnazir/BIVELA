package com.userRegistration.DTO;
import com.userRegistration.utilities.OrderStatus;
import lombok.Builder;
import lombok.Data;
import java.util.List;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data @Builder
public class OrderResponseDTO {
    private Long orderId;
    private String razorpayOrderId;
    private Double totalAmount;
    private OrderStatus status;
    private List<OrderItemDTO> items;

    @Data @Builder
    public static class OrderItemDTO {
        private String productName;
        private String variantDetails;
        private Integer quantity;
        private Double price;
    }
}