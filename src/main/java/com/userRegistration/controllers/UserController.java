package com.userRegistration.controllers;

import com.userRegistration.models.User;
import com.userRegistration.repositories.UserRepository;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/users")
public class UserController {

    private final UserRepository userRepository;

    public UserController(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    @GetMapping("/currentLoggedInUser")
    public ResponseEntity<?> getCurrentUser(Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Not Authenticated");
        }
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
    }

    @GetMapping("/{username}")
    public ResponseEntity<?> getUserByUsername(@PathVariable String username) {
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        return ResponseEntity.ok(user);
    }

    @PutMapping("/update-address")
    public ResponseEntity<?> updateAddress(@RequestBody User addressDetails, Authentication authentication) {
        if (authentication == null) {
            return ResponseEntity.status(401).body("Not Authenticated");
        }
        String username = authentication.getName();
        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new RuntimeException("User not found"));
        
        if (addressDetails.getFirstName() != null) user.setFirstName(addressDetails.getFirstName());
        if (addressDetails.getLastName() != null) user.setLastName(addressDetails.getLastName());
        if (addressDetails.getPhoneNumber() != null) user.setPhoneNumber(addressDetails.getPhoneNumber());
        
        user.setAddress(addressDetails.getAddress());
        user.setCity(addressDetails.getCity());
        user.setState(addressDetails.getState());
        user.setZipCode(addressDetails.getZipCode());
        user.setLatitude(addressDetails.getLatitude());
        user.setLongitude(addressDetails.getLongitude());
        
        return ResponseEntity.ok(userRepository.save(user));
    }
}
