package com.userRegistration.controllers;

import com.userRegistration.DTO.CustomProductRequestDTO;
import com.userRegistration.models.CustomProductRequest;
import com.userRegistration.services.CustomProductRequestService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Schema;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/custom-products")
public class CustomProductRequestController {

    @Autowired
    private CustomProductRequestService service;

    @PostMapping(value = "/request", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<CustomProductRequest> createRequest(
            @RequestPart("request") CustomProductRequestDTO dto,
            @Parameter(schema = @Schema(type = "string", format = "binary"))
            @RequestPart(value = "image", required = false) MultipartFile image) {
        return ResponseEntity.ok(service.createRequest(dto, image));
    }

    @GetMapping("/user/{userId}")
    public ResponseEntity<List<CustomProductRequest>> getUserRequests(@PathVariable Long userId) {
        return ResponseEntity.ok(service.getRequestsByUser(userId));
    }
}
