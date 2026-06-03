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
    private final EmailService emailService;
    private final ShiprocketService shiprocketService;
    private final HubSpotService hubSpotService;

    @Value("${razorpay.key.id}")
    private String keyId;

    @Value("${razorpay.key.secret}")
    private String keySecret;

    @Transactional
    public OrderResponseDTO createOrder(OrderRequestDTO dto, String username) throws Exception {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));

//        if (Boolean.FALSE.equals(user.getIsVerified())) {
//            throw new RuntimeException("User must be verified to place an order");
//        }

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
                    .originalPrice(variant.getPrice())
                    .build());
        }
        RazorpayClient client = new RazorpayClient(keyId, keySecret);
        JSONObject options = new JSONObject();
        
        // Handle Razorpay Test Mode Limit (Max 50,000 INR for standard test keys)
        double totalToCharge = total;
        if (totalToCharge > 50000) {
            totalToCharge = 50000;
        }
        
        options.put("amount", (int) Math.round(totalToCharge * 100));
        options.put("currency", "INR");
        options.put("receipt", "txn_" + System.currentTimeMillis());

        com.razorpay.Order razorOrder = client.orders.create(options);
        Order order = Order.builder()
                .razorpayOrderId(razorOrder.get("id"))
                .totalAmount(total)
                .user(user)
                .status(OrderStatus.PENDING)
                .orderDate(LocalDateTime.now())
                .shippingAddress(dto.getShippingAddress())
                .city(dto.getCity())
                .state(dto.getState())
                .zipCode(dto.getZipCode())
                .latitude(dto.getLatitude())
                .longitude(dto.getLongitude())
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
                confirmPayment(order);
                return true;
            }
        } catch (Exception e) { return false; }
        return false;
    }

    @Transactional
    public boolean handleRazorpayWebhook(String payload, String signature) {
        try {
            if (Utils.verifyWebhookSignature(payload, signature, keySecret)) {
                JSONObject json = new JSONObject(payload);
                String event = json.getString("event");
                
                if ("payment.captured".equals(event)) {
                    JSONObject paymentEntity = json.getJSONObject("payload")
                            .getJSONObject("payment")
                            .getJSONObject("entity");
                    String razorpayOrderId = paymentEntity.getString("order_id");
                    
                    Order order = orderRepository.findByRazorpayOrderId(razorpayOrderId).orElseThrow();
                    confirmPayment(order);
                    return true;
                }
            }
        } catch (Exception e) {
            return false;
        }
        return false;
    }

    private void confirmPayment(Order order) {
        if (order.getStatus() != OrderStatus.PAID) {
            order.setStatus(OrderStatus.PAID);
            order.setPaidDate(LocalDateTime.now());

            for (OrderItem item : order.getItems()) {
                ProductVariant v = item.getVariant();
                v.setStock(v.getStock() - item.getQuantity());
                variantRepository.save(v);
            }

            cartService.removeItemsAfterPurchase(order.getUser().getUsername(), order.getItems());
            
            // Create shipment
            String trackingNumber = shiprocketService.createShipment(order);
            order.setTrackingNumber(trackingNumber);
            
            orderRepository.save(order);
            
            // Send email
            emailService.sendOrderConfirmation(order.getUser().getEmail(), order.getRazorpayOrderId(), order.getTotalAmount());
            
            // Push to HubSpot (Async)
            hubSpotService.pushContactAndDeal(order.getUser(), order);
        }
    }

    @Transactional
    public void updateOrderStatus(Long orderId, OrderStatus status) {
        Order order = orderRepository.findById(orderId).orElseThrow();
        
        boolean statusChanged = order.getStatus() != status;
        order.setStatus(status);

        if (status == OrderStatus.PAID) {
            order.setPaidDate(LocalDateTime.now());
        } else if (status == OrderStatus.SHIPPED) {
            order.setShippedDate(LocalDateTime.now());
        } else if (status == OrderStatus.DELIVERED) {
            order.setDeliveredDate(LocalDateTime.now());
        }

        orderRepository.save(order);
        
        if (statusChanged && order.getUser() != null && order.getUser().getEmail() != null) {
            emailService.sendStatusUpdateEmail(order.getUser().getEmail(), order.getRazorpayOrderId() != null ? order.getRazorpayOrderId() : order.getId().toString(), status.name());
        }
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getUserOrders(String username) {
        return orderRepository.findByUserUsernameOrderByOrderDateDesc(username)
                .stream().map(this::mapToDTO).toList();
    }

    @Transactional(readOnly = true)
    public List<OrderResponseDTO> getAllOrders() {
        return orderRepository.findAll().stream().map(this::mapToDTO).toList();
    }

    private OrderResponseDTO mapToDTO(Order order) {
        User user = order.getUser();
        return OrderResponseDTO.builder()
                .orderId(order.getId())
                .razorpayOrderId(order.getRazorpayOrderId())
                .totalAmount(order.getTotalAmount())
                .status(order.getStatus())
                .orderDate(order.getOrderDate())
                .paidDate(order.getPaidDate())
                .shippedDate(order.getShippedDate())
                .deliveredDate(order.getDeliveredDate())
                .paymentMethod(order.getPaymentMethod())
                .trackingNumber(order.getTrackingNumber())
                .customerName((user.getFirstName() != null ? user.getFirstName() : "") + " " + (user.getLastName() != null ? user.getLastName() : ""))
                .customerEmail(user.getEmail())
                .customerPhone(user.getPhoneNumber())
                .shippingAddress(order.getShippingAddress())
                .city(order.getCity())
                .state(order.getState())
                .zipCode(order.getZipCode())
                .items(order.getItems().stream().map(i -> {
                        String img = i.getVariant().getProduct().getPrimaryImage();
                        // Safety fix for broken local links in DB
                        if (img != null && img.contains("localhost:7071")) {
                            img = null;
                        }
                        return OrderResponseDTO.OrderItemDTO.builder()
                                .productName(i.getVariant().getProduct().getName())
                                .imageUrl(img)
                                .variantDetails(i.getVariant().getColor() + " / " + i.getVariant().getSize())
                                .quantity(i.getQuantity())
                                .price(i.getPriceAtPurchase())
                                .originalPrice(i.getOriginalPrice())
                                .build();
                }).toList())
                .build();
    }
}