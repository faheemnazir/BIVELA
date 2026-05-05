//package com.userRegistration.controllers;
//
//import com.userRegistration.DTO.LoginDTO;
//import com.userRegistration.DTO.UserResponseDTO;
//import com.userRegistration.models.Role;
//import com.userRegistration.models.User;
//import com.userRegistration.services.LoginService;
//import com.userRegistration.utilities.JwtUtil;
//
//import org.springframework.http.HttpStatus;
//import org.springframework.http.ResponseEntity;
//import org.springframework.security.authentication.BadCredentialsException;
//import org.springframework.security.core.userdetails.UserDetails;
//import org.springframework.security.core.authority.SimpleGrantedAuthority;
//import org.springframework.web.bind.annotation.*;
//
//import java.util.stream.Collectors;
//
//@RestController
//@RequestMapping("/api/auth")
//public class AuthController {
//
//    private final LoginService loginService;
//    private final JwtUtil jwtUtil;
//
//    public AuthController(LoginService loginService, JwtUtil jwtUtil) {
//        this.loginService = loginService;
//        this.jwtUtil = jwtUtil;
//    }
//
//    @PostMapping("/login")
//    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {
//
//        try {
//            User user = loginService.login(dto);
//
//            // ✅ Convert real roles -> authorities
//            UserDetails userDetails = new org.springframework.security.core.userdetails.User(
//                    user.getUsername(),
//                    user.getPassword(),
//                    user.getRoles()
//                            .stream()
//                            .map(role -> new SimpleGrantedAuthority(role.getName()))
//                            .collect(Collectors.toList())
//            );
//
//            String token = jwtUtil.generateToken(userDetails);
//
//            return ResponseEntity.ok(
//                    java.util.Map.of(
//                            "token", token,
//                            "user", toDto(user)
//                    )
//            );
//
//        } catch (BadCredentialsException ex) {
//            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
//                    .body("Invalid username/email or password");
//        }
//    }
//
//    private UserResponseDTO toDto(User user) {
//        return UserResponseDTO.builder()
//                .id(user.getId())
//                .username(user.getUsername())
//                .email(user.getEmail())
//                .firstName(user.getFirstName())
//                .lastName(user.getLastName())
//                .roles(
//                        user.getRoles()
//                                .stream()
//                                .map(Role::getName)
//                                .collect(java.util.stream.Collectors.toSet())
//                )
//                .createdAt(user.getCreatedAt())
//                .build();
//    }
//}

package com.userRegistration.controllers;

import com.userRegistration.DTO.LoginDTO;
import com.userRegistration.DTO.UserResponseDTO;
import com.userRegistration.models.Role;
import com.userRegistration.models.User;
import com.userRegistration.services.LoginService;
import com.userRegistration.utilities.JwtUtil;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final LoginService loginService;
    private final JwtUtil jwtUtil;

    public AuthController(LoginService loginService, JwtUtil jwtUtil) {
        this.loginService = loginService;
        this.jwtUtil = jwtUtil;
    }

    // 🔥 LOGIN API
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginDTO dto) {

        try {
            // 1. authenticate user (username/email + password)
            User user = loginService.login(dto);

            // 2. generate token (simple telusko style)
            String token = jwtUtil.generateToken(user.getUsername());

            // 3. return response
            return ResponseEntity.ok(
                    Map.of(
                            "token", token,
                            "user", toDto(user)
                    )
            );

        } catch (BadCredentialsException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body("Invalid username/email or password");
        }
    }

    // 🔥 DTO MAPPING (CLEAN + FLAT)
    private UserResponseDTO toDto(User user) {
        return UserResponseDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .firstName(user.getFirstName())
                .lastName(user.getLastName())

                // ✔ ONLY ROLE NAMES (NO SPRING SECURITY OBJECTS)
                .roles(
                        user.getRoles()
                                .stream()
                                .map(Role::getName)
                                .collect(Collectors.toSet())
                )

                .createdAt(user.getCreatedAt())
                .build();
    }
}