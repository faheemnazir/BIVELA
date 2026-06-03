package com.userRegistration.services;

import com.userRegistration.models.Order;
import com.userRegistration.models.User;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Service
public class HubSpotService {

    @Async
    public void pushContactAndDeal(User user, Order order) {
        // Mock HubSpot API call
        System.out.println("Pushing to HubSpot in background. User: " + user.getEmail() + ", Order: " + order.getId());
        try {
            Thread.sleep(2000); // Simulate network delay
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }
        System.out.println("HubSpot push completed for order: " + order.getId());
    }
}
