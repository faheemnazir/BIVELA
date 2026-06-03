package com.userRegistration.models;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "custom_product_request", indexes = {
    @Index(name = "idx_cpr_user", columnList = "user_id"),
    @Index(name = "idx_cpr_status", columnList = "status")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CustomProductRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    private String size;
    private String color;
    private String designDescription;
    private String designImageUrl;

    private String status; // PENDING, APPROVED, IN_PROGRESS, COMPLETED
}
