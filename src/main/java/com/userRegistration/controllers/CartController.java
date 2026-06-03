package com.userRegistration.controllers;

import com.userRegistration.DTO.CartRequestDTO;
import com.userRegistration.DTO.CartResponseDTO;
import com.userRegistration.services.CartService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/cart")
@RequiredArgsConstructor
public class CartController {
    private final CartService cartService;

    @PostMapping("/add")
    public ResponseEntity<?> addToCart(@RequestBody CartRequestDTO dto, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Not Authenticated");
        cartService.addToCart(dto, auth.getName());
        return ResponseEntity.ok("Added to cart");
    }

    @GetMapping
    public ResponseEntity<?> getMyCart(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Not Authenticated");
        return ResponseEntity.ok(cartService.getCart(auth.getName()));
    }

    @DeleteMapping("/clear")
    public ResponseEntity<?> clearCart(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Not Authenticated");
        cartService.clearCart(auth.getName());
        return ResponseEntity.ok("Cart cleared");
    }

    @DeleteMapping("/remove/{variantId}")
    public ResponseEntity<?> removeItem(@PathVariable Long variantId, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Not Authenticated");
        cartService.removeItemManually(auth.getName(), variantId);
        return ResponseEntity.ok("Item removed");
    }
}