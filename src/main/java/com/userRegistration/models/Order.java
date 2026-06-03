package com.userRegistration.models;

import com.userRegistration.utilities.OrderStatus;
import jakarta.persistence.*;
import lombok.*;
import java.time.LocalDateTime;
import java.util.List;

@Entity
@Table(name = "product_orders", indexes = {
    @Index(name = "idx_order_user_id", columnList = "user_id"),
    @Index(name = "idx_order_razorpay", columnList = "razorpayOrderId"),
    @Index(name = "idx_order_status", columnList = "status")
})
@Data @NoArgsConstructor @AllArgsConstructor @Builder
public class Order {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String razorpayOrderId;
    private String razorpayPaymentId;

    @Enumerated(EnumType.STRING)
    private OrderStatus status;

    private Double totalAmount;
    private LocalDateTime orderDate;
    private LocalDateTime paidDate;
    private LocalDateTime shippedDate;
    private LocalDateTime deliveredDate;
    private String paymentMethod; // e.g., "UPI", "CARD", "NET_BANKING"
    private String trackingNumber;

    @ManyToOne
    @JoinColumn(name = "user_id")
    private User user;

    private String shippingAddress;
    private String city;
    private String state;
    private String zipCode;
    private Double latitude;
    private Double longitude;

    @Builder.Default
    @OneToMany(mappedBy = "order", cascade = CascadeType.ALL)
    private List<OrderItem> items = new java.util.ArrayList<>();
}