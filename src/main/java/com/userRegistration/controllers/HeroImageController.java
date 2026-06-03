package com.userRegistration.controllers;

import com.userRegistration.DTO.HeroImageDTO;
import com.userRegistration.services.HeroImageService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/api/hero-images")
@RequiredArgsConstructor
public class HeroImageController {

    private final HeroImageService heroImageService;

    @PostMapping
    public ResponseEntity<HeroImageDTO> uploadHeroImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam("name") String name) {
        
        HeroImageDTO savedImage = heroImageService.uploadHeroImage(file, name);
        return ResponseEntity.ok(savedImage);
    }

    @GetMapping
    public ResponseEntity<List<HeroImageDTO>> getAllHeroImages() {
        return ResponseEntity.ok(heroImageService.getAllHeroImages());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteHeroImage(@PathVariable Long id) {
        heroImageService.deleteHeroImage(id);
        return ResponseEntity.ok().build();
    }
}
