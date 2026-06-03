package com.userRegistration.services;

import com.userRegistration.DTO.CustomProductRequestDTO;
import com.userRegistration.models.CustomProductRequest;
import com.userRegistration.models.User;
import com.userRegistration.repositories.CustomProductRequestRepository;
import com.userRegistration.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@Service
public class CustomProductRequestService {

    @Autowired
    private CustomProductRequestRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private CloudinaryService cloudinaryService;

    public CustomProductRequest createRequest(CustomProductRequestDTO dto, MultipartFile image) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String imageUrl = dto.getDesignImageUrl();
        if (image != null && !image.isEmpty()) {
            imageUrl = cloudinaryService.uploadImage(image);
        }

        CustomProductRequest request = CustomProductRequest.builder()
                .user(user)
                .size(dto.getSize())
                .color(dto.getColor())
                .designDescription(dto.getDesignDescription())
                .designImageUrl(imageUrl)
                .status("PENDING")
                .build();

        return repository.save(request);
    }

    public List<CustomProductRequest> getRequestsByUser(Long userId) {
        return repository.findByUserId(userId);
    }

    public List<CustomProductRequest> getAllRequests() {
        return repository.findAll();
    }

    @Autowired
    private EmailService emailService;

    public CustomProductRequest updateStatus(Long requestId, String status) {
        CustomProductRequest request = repository.findById(requestId)
                .orElseThrow(() -> new RuntimeException("Request not found"));
        
        boolean statusChanged = !status.equals(request.getStatus());
        request.setStatus(status);
        
        CustomProductRequest savedRequest = repository.save(request);
        
        if (statusChanged && request.getUser() != null && request.getUser().getEmail() != null) {
            emailService.sendCustomRequestStatusEmail(request.getUser().getEmail(), request.getId(), status);
        }
        
        return savedRequest;
    }
}
