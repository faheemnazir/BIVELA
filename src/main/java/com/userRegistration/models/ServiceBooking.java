package com.userRegistration.models;

import jakarta.persistence.*;
import lombok.*;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ServiceBooking {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnoreProperties({"email", "firstName", "lastName", "roles", "createdAt"})
    private User user;

    private String serviceType; // HOME_SERVICE, PICKUP, RETURN, DELIVERY
    private LocalDateTime scheduledDate;

    private String address;
    private String phoneNumber;
    private Double latitude;
    private Double longitude;

    private String status; // PENDING, CONFIRMED, COMPLETED, CANCELLED
}
