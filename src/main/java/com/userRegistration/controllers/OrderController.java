package com.userRegistration.controllers;

import com.userRegistration.DTO.*;
import com.userRegistration.services.OrderService;
import com.userRegistration.utilities.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/initiate")
    public ResponseEntity<?> initiateOrder(@RequestBody OrderRequestDTO dto, Authentication auth) {
        if (auth == null) {
            return ResponseEntity.status(401).body("User must be logged in to place an order");
        }
        try {
            return ResponseEntity.ok(orderService.createOrder(dto, auth.getName()));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(e.getMessage());
        }
    }

    @PostMapping("/verify")
    public ResponseEntity<String> verifyPayment(@RequestBody PaymentVerificationDTO verification) {
        if (orderService.verifyPayment(verification)) {
            return ResponseEntity.ok("Payment Verified");
        }
        return ResponseEntity.badRequest().body("Invalid Signature");
    }

    @GetMapping("/my-orders")
    public ResponseEntity<List<OrderResponseDTO>> getMyOrders(Authentication auth) {
        return ResponseEntity.ok(orderService.getUserOrders(auth.getName()));
    }

    @PatchMapping("/{id}/status")
    public ResponseEntity<Void> updateStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        return ResponseEntity.ok().build();
    }
}