package com.userRegistration.services;

import com.userRegistration.DTO.ReviewRequestDTO;
import com.userRegistration.models.Product;
import com.userRegistration.models.Review;
import com.userRegistration.models.User;
import com.userRegistration.repositories.ProductRepository;
import com.userRegistration.repositories.ReviewRepository;
import com.userRegistration.repositories.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ReviewService {

    private final ReviewRepository reviewRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    public Review addReview(ReviewRequestDTO dto) {

        Product product = productRepository.findById(dto.getProductId())
                .orElseThrow(() -> new RuntimeException("Product not found"));

        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        Review review = Review.builder()
                .rating(dto.getRating())
                .comment(dto.getComment())
                .product(product)
                .user(user)
                .build();

        return reviewRepository.save(review);
    }

    public List<Review> getReviewsByProduct(Long productId) {
        return reviewRepository.findByProductId(productId);
    }
}
