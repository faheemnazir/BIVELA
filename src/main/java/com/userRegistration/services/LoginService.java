package com.userRegistration.services;

import com.userRegistration.DTO.LoginDTO;
import com.userRegistration.models.User;
import com.userRegistration.repositories.UserRepository;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.stereotype.Service;

@Service
public class LoginService {

    private final AuthenticationManager authenticationManager;
    private final UserRepository userRepository;

    public LoginService(AuthenticationManager authenticationManager, UserRepository userRepository) {
        this.authenticationManager = authenticationManager;
        this.userRepository = userRepository;
    }
    public User login(LoginDTO dto) {
        try {
            Authentication auth = authenticationManager.authenticate(
                    new UsernamePasswordAuthenticationToken(dto.getUsernameOrEmail(), dto.getPassword())
            );
            // Authentication successful. Load full User entity (by username or email)
            return userRepository.findByUsernameOrEmail(dto.getUsernameOrEmail(), dto.getUsernameOrEmail())
                    .orElseThrow(() -> new BadCredentialsException("Authenticated user not found"));
        } catch (AuthenticationException ex) {
            throw new BadCredentialsException("Invalid username/email or password");
        }
    }
}
