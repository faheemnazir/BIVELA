package com.userRegistration.controllers;

import com.userRegistration.models.Wishlist;
import com.userRegistration.services.WishlistService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/wishlist")
@RequiredArgsConstructor
public class WishlistController {

    private final WishlistService wishlistService;

    @GetMapping
    public ResponseEntity<?> getWishlist(Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Not Authenticated");
        return ResponseEntity.ok(wishlistService.getWishlist(auth.getName()));
    }

    @PostMapping("/add/{variantId}")
    public ResponseEntity<?> addToWishlist(@PathVariable Long variantId, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Not Authenticated");
        wishlistService.addToWishlist(auth.getName(), variantId);
        return ResponseEntity.ok().build();
    }

    @DeleteMapping("/remove/{variantId}")
    public ResponseEntity<?> removeFromWishlist(@PathVariable Long variantId, Authentication auth) {
        if (auth == null) return ResponseEntity.status(401).body("Not Authenticated");
        wishlistService.removeFromWishlist(auth.getName(), variantId);
        return ResponseEntity.ok().build();
    }
}
