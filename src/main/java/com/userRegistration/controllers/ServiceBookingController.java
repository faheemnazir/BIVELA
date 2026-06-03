package com.userRegistration.controllers;

import com.userRegistration.DTO.ServiceBookingDTO;
import com.userRegistration.models.ServiceBooking;
import com.userRegistration.services.ServiceBookingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/service-bookings")
public class ServiceBookingController {

    @Autowired
    private ServiceBookingService service;

    @PostMapping("/book")
    public ResponseEntity<ServiceBooking> createBooking(@RequestBody ServiceBookingDTO dto) {
        return ResponseEntity.ok(service.createBooking(dto));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<ServiceBooking>> getUserBookings(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getBookingsByUser(userId));
    }

    // Admin endpoint to update the status of a booking
    @PatchMapping("/{bookingId}/status")
    public ResponseEntity<ServiceBooking> updateBookingStatus(
            @PathVariable Long bookingId,
            @RequestParam String status) {
        return ResponseEntity.ok(service.updateBookingStatus(bookingId, status));
    }
}
