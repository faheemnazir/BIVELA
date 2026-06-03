package com.userRegistration.services;

import com.userRegistration.DTO.CartRequestDTO;
import com.userRegistration.DTO.CartResponseDTO;
import com.userRegistration.models.*;
import com.userRegistration.repositories.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class CartService {
    private final CartRepository cartRepository;
    private final WishlistRepository wishlistRepository;
    private final ProductVariantRepository variantRepository;
    private final UserRepository userRepository;

    @Transactional
    public void addToCart(CartRequestDTO dto, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Cart cart = cartRepository.findByUserUsername(username)
                .orElseGet(() -> cartRepository.save(Cart.builder().user(user).items(new ArrayList<>()).build()));

        Optional<CartItem> existing = cart.getItems().stream()
                .filter(i -> i.getVariant().getId().equals(dto.getVariantId())).findFirst();

        if (existing.isPresent()) {
            existing.get().setQuantity(existing.get().getQuantity() + dto.getQuantity());
        } else {
            ProductVariant v = variantRepository.findById(dto.getVariantId()).orElseThrow();
            cart.getItems().add(CartItem.builder().cart(cart).variant(v).quantity(dto.getQuantity()).build());
        }
        cartRepository.save(cart);
    }

    @Transactional
    public void clearCart(String username) {
        Cart cart = cartRepository.findByUserUsername(username)
                .orElseThrow(() -> new RuntimeException("Cart not found"));
        cart.getItems().clear();
        cartRepository.save(cart);
    }

    @Transactional
    public void removeItemsAfterPurchase(String username, List<OrderItem> purchasedItems) {
        Cart cart = cartRepository.findByUserUsername(username).orElseThrow();
        List<Long> boughtIds = purchasedItems.stream().map(i -> i.getVariant().getId()).toList();
        cart.getItems().removeIf(item -> boughtIds.contains(item.getVariant().getId()));
        cartRepository.save(cart);
    }

    @Transactional
    public void removeItemManually(String username, Long variantId) {
        Cart cart = cartRepository.findByUserUsername(username).orElseThrow();
        cart.getItems().removeIf(item -> item.getVariant().getId().equals(variantId));
        cartRepository.save(cart);
    }

    @Transactional(readOnly = true)
    public CartResponseDTO getCart(String username) {
        Cart cart = cartRepository.findByUserUsername(username).orElse(null);
        if (cart == null) {
            return CartResponseDTO.builder()
                    .items(new ArrayList<>())
                    .totalPrice(0.0)
                    .build();
        }
        double total = cart.getItems().stream().mapToDouble(i -> 
            (i.getVariant().getDiscountPrice() != null ? i.getVariant().getDiscountPrice() : i.getVariant().getPrice()) * i.getQuantity()
        ).sum();
        
        return CartResponseDTO.builder().totalPrice(total).items(cart.getItems().stream().map(i ->
                CartResponseDTO.CartItemDTO.builder()
                        .cartItemId(i.getId())
                        .variantId(i.getVariant().getId())
                        .productName(i.getVariant().getProduct().getName())
                        .details(i.getVariant().getColor() + " / " + i.getVariant().getSize())
                        .productImage(i.getVariant().getProduct().getPrimaryImage())
                        .price(i.getVariant().getDiscountPrice() != null ? i.getVariant().getDiscountPrice() : i.getVariant().getPrice())
                        .quantity(i.getQuantity())
                        .build()
        ).collect(Collectors.toList())).build();
    }

    @Transactional
    public void addToWishlist(Long variantId, String username) {
        User user = userRepository.findByUsername(username).orElseThrow();
        Wishlist wishlist = wishlistRepository.findByUserUsername(username)
                .orElseGet(() -> wishlistRepository.save(Wishlist.builder().user(user).variants(new HashSet<>()).build()));

        ProductVariant variant = variantRepository.findById(variantId).orElseThrow();
        wishlist.getVariants().add(variant);
        wishlistRepository.save(wishlist);
    }

    @Transactional(readOnly = true)
    public List<Cart> getAllCarts() {
        return cartRepository.findAll();
    }
}