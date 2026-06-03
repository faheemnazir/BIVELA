package com.userRegistration.services;

import com.userRegistration.models.Order;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class ShiprocketService {

    public String createShipment(Order order) {
        // Mock Shiprocket API call
        System.out.println("Creating Shiprocket shipment for order: " + order.getId());
        
        // Return a dummy tracking number
        return "SR-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
    }
}
