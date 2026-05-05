package com.userRegistration.services;

import com.userRegistration.DTO.RegistrationDTO;
import com.userRegistration.handlers.UserAlreadyExistsException;
import com.userRegistration.models.Role;
import com.userRegistration.models.User;
import com.userRegistration.repositories.RoleRepository;
import com.userRegistration.repositories.UserRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Set;

@Service
public class RegistrationService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;

    public RegistrationService(UserRepository userRepository,
                               RoleRepository roleRepository,
                               PasswordEncoder passwordEncoder) {
        this.userRepository = userRepository;
        this.roleRepository = roleRepository;
        this.passwordEncoder = passwordEncoder;
    }

    public User register(RegistrationDTO dto) {

        Role roleUser = roleRepository.findByName("ROLE_USER")
                .orElseGet(() -> {
                    Role defaultRole = new Role();
                    defaultRole.setName("ROLE_USER");
                    return defaultRole;
                });


        System.out.println(roleRepository.findByName("ROLE_USER"));
        User user = User.builder()
                .username(dto.getUsername())
                .email(dto.getEmail())
                .password(passwordEncoder.encode(dto.getPassword()))
                .firstName(dto.getFirstName())
                .lastName(dto.getLastName())
                .roles(new java.util.HashSet<>()) // important
                .build();

        user.getRoles().add(roleUser);

        return userRepository.save(user);
    }
}