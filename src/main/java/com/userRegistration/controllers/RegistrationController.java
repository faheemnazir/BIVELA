package com.userRegistration.controllers;

import com.userRegistration.DTO.RegistrationDTO;
import com.userRegistration.DTO.UserResponseDTO;
import com.userRegistration.handlers.UserAlreadyExistsException;
import com.userRegistration.models.Role;
import com.userRegistration.models.User;
import com.userRegistration.services.RegistrationService;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/auth")
public class RegistrationController {

    private final RegistrationService registrationService;

    public RegistrationController(RegistrationService registrationService) {
        this.registrationService = registrationService;
    }

    @PostMapping("/register")
    public ResponseEntity<UserResponseDTO> register(@RequestBody RegistrationDTO dto) {
        User user = registrationService.register(dto);
        UserResponseDTO resp = toDto(user);
        return ResponseEntity.status(HttpStatus.CREATED).body(resp);
    }

    @GetMapping("/verify")
    public ResponseEntity<String> verifyUser(@RequestParam String token) {
        boolean verified = registrationService.verifyUser(token);
        if (verified) {
            return ResponseEntity.ok("Account verified successfully! You can now log in and place orders.");
        } else {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body("Invalid or expired verification token.");
        }
    }

    @ExceptionHandler(UserAlreadyExistsException.class)
    public ResponseEntity<String> handleConflict(UserAlreadyExistsException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(ex.getMessage());
    }

    private UserResponseDTO toDto(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())
                .roles(
                        user.getRoles()
                                .stream()
                                .map(Role::getName)
                                .collect(java.util.stream.Collectors.toSet())
                )

                .createdAt(user.getCreatedAt())
                .build();

    }
}

