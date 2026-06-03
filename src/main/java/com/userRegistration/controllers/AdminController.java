package com.userRegistration.controllers;

import com.userRegistration.DTO.OrderResponseDTO;
import com.userRegistration.models.*;
import com.userRegistration.services.*;
import com.userRegistration.utilities.OrderStatus;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@PreAuthorize("hasRole('ADMIN')")
public class AdminController {

    private final OrderService orderService;
    private final CustomProductRequestService customRequestService;
    private final ServiceBookingService bookingService;
    private final CartService cartService;
    private final WishlistService wishlistService;
    private final com.userRegistration.repositories.UserRepository userRepository;

    // --- Order Management ---
    @GetMapping("/orders")
    public ResponseEntity<List<OrderResponseDTO>> getAllOrders() {
        return ResponseEntity.ok(orderService.getAllOrders());
    }

    @PatchMapping("/orders/{id}/status")
    public ResponseEntity<Void> updateOrderStatus(@PathVariable Long id, @RequestParam OrderStatus status) {
        orderService.updateOrderStatus(id, status);
        // Here you could trigger a notification service
        if (status == OrderStatus.SHIPPED) {
            System.out.println("Notification: Order " + id + " has been shipped!");
        } else if (status == OrderStatus.DELIVERED) {
            System.out.println("Notification: Order " + id + " has been delivered!");
        }
        return ResponseEntity.ok().build();
    }

    // --- Custom Product Request Management ---
    @GetMapping("/custom-requests")
    public ResponseEntity<List<CustomProductRequest>> getAllCustomRequests() {
        return ResponseEntity.ok(customRequestService.getAllRequests());
    }

    @PatchMapping("/custom-requests/{id}/status")
    public ResponseEntity<CustomProductRequest> updateCustomRequestStatus(@PathVariable Long id,
            @RequestParam String status) {
        return ResponseEntity.ok(customRequestService.updateStatus(id, status));
    }

    // --- Service Booking Management ---
    @GetMapping("/service-bookings")
    public ResponseEntity<List<ServiceBooking>> getAllServiceBookings() {
        return ResponseEntity.ok(bookingService.getAllBookings());
    }

    @PatchMapping("/service-bookings/{id}/status")
    public ResponseEntity<ServiceBooking> updateBookingStatus(@PathVariable Long id, @RequestParam String status) {
        return ResponseEntity.ok(bookingService.updateBookingStatus(id, status));
    }

    @GetMapping("/users")
    public ResponseEntity<List<com.userRegistration.models.User>> getAllUsers() {
        return ResponseEntity.ok(userRepository.findAll());
    }
}
