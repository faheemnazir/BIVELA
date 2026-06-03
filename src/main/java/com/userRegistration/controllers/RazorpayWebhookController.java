package com.userRegistration.controllers;

import com.userRegistration.services.OrderService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders/webhook")
@RequiredArgsConstructor
public class RazorpayWebhookController {

    private final OrderService orderService;

    @PostMapping("/razorpay")
    public ResponseEntity<?> handleRazorpayWebhook(
            @RequestBody String payload,
            @RequestHeader("X-Razorpay-Signature") String signature) {
        
        boolean processed = orderService.handleRazorpayWebhook(payload, signature);
        if (processed) {
            return ResponseEntity.ok().build();
        } else {
            return ResponseEntity.badRequest().body("Webhook verification failed or event not handled");
        }
    }
}
