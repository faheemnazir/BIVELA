package com.userRegistration.repositories;

import com.userRegistration.models.Review;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ReviewRepository extends JpaRepository<Review, Long> {

    // Reviews for a product
    List<Review> findByProductId(Long productId);

    // Reviews by a user
    List<Review> findByUserId(Long userId);
}