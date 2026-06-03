package com.userRegistration.services;

import com.userRegistration.models.ProductVariant;
import com.userRegistration.models.User;
import com.userRegistration.models.Wishlist;
import com.userRegistration.repositories.ProductVariantRepository;
import com.userRegistration.repositories.UserRepository;
import com.userRegistration.repositories.WishlistRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class WishlistService {

    private final WishlistRepository wishlistRepository;
    private final UserRepository userRepository;
    private final ProductVariantRepository variantRepository;

    @Transactional
    public Wishlist getWishlist(String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        return wishlistRepository.findByUser(user)
                .orElseGet(() -> wishlistRepository.save(Wishlist.builder().user(user).build()));
    }

    @Transactional
    public void addToWishlist(String username, Long variantId) {
        Wishlist wishlist = getWishlist(username);
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new RuntimeException("Variant not found"));
        
        wishlist.getVariants().add(variant);
        wishlistRepository.save(wishlist);
    }

    @Transactional
    public void removeFromWishlist(String username, Long variantId) {
        Wishlist wishlist = getWishlist(username);
        ProductVariant variant = variantRepository.findById(variantId)
                .orElseThrow(() -> new RuntimeException("Variant not found"));
        
        wishlist.getVariants().remove(variant);
        wishlistRepository.save(wishlist);
    }

    @Transactional(readOnly = true)
    public List<Wishlist> getAllWishlists() {
        return wishlistRepository.findAll();
    }
}
