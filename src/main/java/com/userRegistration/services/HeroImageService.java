package com.userRegistration.services;

import com.userRegistration.DTO.HeroImageDTO;
import com.userRegistration.models.HeroImage;
import com.userRegistration.repositories.HeroImageRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class HeroImageService {

    private final HeroImageRepository heroImageRepository;
    private final CloudinaryService cloudinaryService;

    public HeroImageDTO uploadHeroImage(MultipartFile file, String name) {
        String imageUrl = cloudinaryService.uploadImage(file);
        
        HeroImage heroImage = HeroImage.builder()
                .name(name)
                .imageUrl(imageUrl)
                .build();
                
        HeroImage savedImage = heroImageRepository.save(heroImage);
        
        return mapToDTO(savedImage);
    }

    public List<HeroImageDTO> getAllHeroImages() {
        return heroImageRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }

    public void deleteHeroImage(Long id) {
        heroImageRepository.deleteById(id);
    }

    private HeroImageDTO mapToDTO(HeroImage heroImage) {
        return HeroImageDTO.builder()
                .id(heroImage.getId())
                .name(heroImage.getName())
                .imageUrl(heroImage.getImageUrl())
                .build();
    }
}
