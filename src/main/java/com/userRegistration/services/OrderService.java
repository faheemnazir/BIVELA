package com.userRegistration.services;

import com.razorpay.RazorpayClient;
import com.razorpay.Utils;
import com.userRegistration.DTO.*;
import com.userRegistration.models.*;
import com.userRegistration.repositories.*;
import com.userRegistration.utilities.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.json.JSONObject;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;
    private final CartService cartService;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO dto, String username) throws Exception {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

        double total = 0;
        List<OrderItem> orderItems = new ArrayList<>();

        for (var itemReq : dto.getItems()) {
            ProductVariant variant = variantRepository.findById(itemReq.getVariantId())
                    .orElseThrow(() -> new RuntimeException("Variant not found"));
            if (variant.getStock() < itemReq.getQuantity()) {
                throw new RuntimeException("Insufficient stock for: " + variant.getSku());
            }
            double effectivePrice = variant.getEffectivePrice();
            total += effectivePrice * itemReq.getQuantity();

            orderItems.add(OrderItem.builder()
                    .variant(variant)
                    .quantity(itemReq.getQuantity())
                    .priceAtPurchase(effectivePrice)
                    .build());
        }
        RazorpayClient client = new RazorpayClient(keyId, keySecret);
        JSONObject options = new JSONObject();
        options.put("amount", (int) Math.round(total * 100));
        options.put("currency", "INR");
        options.put("receipt", "txn_" + System.currentTimeMillis());

        com.razorpay.Order razorOrder = client.orders.create(options);
        Order order = Order.builder()
                .razorpayOrderId(razorOrder.get("id"))
                .totalAmount(total)
                .user(user)
                .status(OrderStatus.PENDING)
                .orderDate(LocalDateTime.now())
                .build();

        Order savedOrder = orderRepository.save(order);

        for (OrderItem item : orderItems) {
            item.setOrder(savedOrder);
        }
        savedOrder.setItems(orderItems);

        return mapToDTO(orderRepository.save(savedOrder));
    }
    @Transactional
    public boolean verifyPayment(PaymentVerificationDTO verification) {
        try {
            JSONObject attributes = new JSONObject();
            attributes.put("razorpay_order_id", verification.getRazorpayOrderId());
            attributes.put("razorpay_payment_id", verification.getRazorpayPaymentId());
            attributes.put("razorpay_signature", verification.getRazorpaySignature());

            if (Utils.verifyPaymentSignature(attributes, keySecret)) {
                Order order = orderRepository.findByRazorpayOrderId(verification.getRazorpayOrderId()).orElseThrow();
                order.setStatus(OrderStatus.PAID);

                for (OrderItem item : order.getItems()) {
                    ProductVariant v = item.getVariant();
                    v.setStock(v.getStock() - item.getQuantity());
                    variantRepository.save(v);
                }

                cartService.removeItemsAfterPurchase(order.getUser().getUsername(), order.getItems());
                orderRepository.save(order);
                return true;
            }
        } catch (Exception e) { return false; }
        return false;
    }

    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        order.setStatus(status);
        orderRepository.save(order);
    }

    public List<OrderResponseDTO> getUserOrders(String username) {
        return orderRepository.findByUserUsernameOrderByOrderDateDesc(username)
                .stream().map(this::mapToDTO).toList();
    }

    private OrderResponseDTO mapToDTO(Order order) {
        return OrderResponseDTO.builder().orderId(order.getId())
                .razorpayOrderId(order.getRazorpayOrderId()).totalAmount(order.getTotalAmount())
                .status(order.getStatus()).items(order.getItems().stream().map(i ->
                        OrderResponseDTO.OrderItemDTO.builder()
                                .productName(i.getVariant().getProduct().getName())
                                .variantDetails(i.getVariant().getColor() + " / " + i.getVariant().getSize())
                                .quantity(i.getQuantity()).price(i.getPriceAtPurchase()).build()).toList()).build();
    }
}