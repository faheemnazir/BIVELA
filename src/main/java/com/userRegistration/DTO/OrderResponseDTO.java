package com.userRegistration.DTO;
import com.userRegistration.utilities.OrderStatus;
import lombok.Builder;
import lombok.Data;
import java.util.List;

@Data @Builder
public class OrderResponseDTO {
    private Long orderId;
    private String razorpayOrderId;
    private Double totalAmount;
    private OrderStatus status;
    private java.time.LocalDateTime orderDate;
    private java.time.LocalDateTime paidDate;
    private java.time.LocalDateTime shippedDate;
    private java.time.LocalDateTime deliveredDate;
    private String paymentMethod;
    private String trackingNumber;
    private List<OrderItemDTO> items;
    
    // Delivery Details
    private String shippingAddress;
    private String city;
    private String state;
    private String zipCode;

    // User details for Admin Panel
    private String customerName;
    private String customerEmail;
    private String customerPhone;

    @Data @Builder
    public static class OrderItemDTO {
        private String productName;
        private String imageUrl;
        private String variantDetails;
        private Integer quantity;
        private Double price;
        private Double originalPrice;
    }
}