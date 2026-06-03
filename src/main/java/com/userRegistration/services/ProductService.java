package com.userRegistration.services;

import com.userRegistration.DTO.*;
import com.userRegistration.models.*;
import com.userRegistration.repositories.*;
import com.cloudinary.Cloudinary;
import com.cloudinary.utils.ObjectUtils;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final ProductImageRepository imageRepository;
    private final Cloudinary cloudinary;

    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "products", allEntries = true)
    public ProductResponseDTO createProduct(ProductRequestDTO dto, List<MultipartFile> files) {

        Category category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        }
        
        if (category == null && dto.getCategoryName() != null && !dto.getCategoryName().trim().isEmpty()) {
            String catName = dto.getCategoryName().trim();
            category = categoryRepository.findByName(catName).orElse(null);
            if (category == null) {
                Category newCat = Category.builder()
                        .name(catName)
                        .description(catName + " Category")
                        .build();
                category = categoryRepository.save(newCat);
            }
        }
        
        if (category == null) {
            throw new RuntimeException("Valid Category ID or Category Name is required");
        }

        Product product = Product.builder()
                .name(dto.getName())
                .description(dto.getDescription())
                .isActive(true)
                .category(category)
                .build();

        if (dto.getVariants() != null && !dto.getVariants().isEmpty()) {
            List<ProductVariant> variants = dto.getVariants().stream()
                    .map(v -> ProductVariant.builder()
                            .size(v.getSize())
                            .color(v.getColor())
                            .price(v.getPrice())
                            .stock(v.getStock())
                            .product(product) // This link is vital for the Foreign Key
                            .build()
                    ).toList();
            product.setVariants(variants);
        }
        Product savedProduct = productRepository.save(product);

        if (files != null && !files.isEmpty()) {
            List<ProductImage> images = new ArrayList<>();
            for (int i = 0; i < files.size(); i++) {
                String url = uploadToCloudinary(files.get(i));
                images.add(ProductImage.builder()
                        .imageUrl(url)
                        .isPrimary(i == 0) // First image is primary
                        .product(savedProduct)
                        .build());
            }
            imageRepository.saveAll(images);
            savedProduct.setImages(images); // Set back for DTO mapping
        }

        return mapToDTO(savedProduct);
    }

    @Transactional(readOnly = true)
    @org.springframework.cache.annotation.Cacheable("products")
    public List<ProductResponseDTO> getAllProducts() {
        return productRepository.findAll().stream()
                .map(this::mapToDTO)
                .toList();
    }

    @Transactional(readOnly = true)
    @org.springframework.cache.annotation.Cacheable(value = "products", key = "#id")
    public ProductResponseDTO getProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));
        return mapToDTO(product);
    }

    @Transactional
    @org.springframework.cache.annotation.CacheEvict(value = "products", allEntries = true)
    public ProductResponseDTO updateProduct(Long id, ProductRequestDTO dto) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Product not found"));

        Category category = null;
        if (dto.getCategoryId() != null) {
            category = categoryRepository.findById(dto.getCategoryId()).orElse(null);
        }
        
        if (category == null && dto.getCategoryName() != null && !dto.getCategoryName().trim().isEmpty()) {
            String catName = dto.getCategoryName().trim();
            category = categoryRepository.findByName(catName).orElse(null);
            if (category == null) {
                Category newCat = Category.builder()
                        .name(catName)
                        .description(catName + " Category")
                        .build();
                category = categoryRepository.save(newCat);
            }
        }
        
        if (category == null) {
            throw new RuntimeException("Valid Category ID or Category Name is required");
        }

        product.setName(dto.getName());
        product.setDescription(dto.getDescription());
        product.setCategory(category);

        return mapToDTO(productRepository.save(product));
    }

    @org.springframework.cache.annotation.CacheEvict(value = "products", allEntries = true)
    public void deleteProduct(Long id) {
        if (!productRepository.existsById(id)) {
            throw new RuntimeException("Product not found");
        }
        productRepository.deleteById(id);
    }

    private String uploadToCloudinary(MultipartFile file) {
        try {
            Map uploadResult = cloudinary.uploader().upload(file.getBytes(), ObjectUtils.emptyMap());
            return uploadResult.get("secure_url").toString();
        } catch (Exception e) {
            throw new RuntimeException("Image upload failed: " + e.getMessage());
        }
    }

    private ProductResponseDTO mapToDTO(Product product) {
        // Calculate Rating
        double avg = (product.getReviews() != null) ?
                product.getReviews().stream().mapToInt(Review::getRating).average().orElse(0.0) : 0.0;

        int total = (product.getReviews() != null) ? product.getReviews().size() : 0;

        // Find Primary Image
        String primary = (product.getImages() != null) ?
                product.getImages().stream()
                .filter(ProductImage::getIsPrimary)
                .map(ProductImage::getImageUrl)
                .findFirst().orElse(null) : null;

        return ProductResponseDTO.builder()
                .id(product.getId())
                .name(product.getName())
                .description(product.getDescription())
                .categoryName(product.getCategory() != null ? product.getCategory().getName() : "Uncategorized")
                .averageRating(avg)
                .totalReviews(total)
                .basePrice(product.getStartingPrice())
                .primaryImage(primary)
                .variants(product.getVariants() != null ? product.getVariants().stream().map(v ->
                        ProductVariantDTO.builder()
                        .id(v.getId()).size(v.getSize()).color(v.getColor())
                        .price(v.getPrice()).discountPrice(v.getDiscountPrice()).stock(v.getStock()).build()
                ).toList() : List.of())
                .images(product.getImages() != null ? product.getImages().stream().map(i ->
                        ProductImageDTO.builder().imageUrl(i.getImageUrl()).isPrimary(i.getIsPrimary()).build()
                ).toList() : List.of())
                .reviews(product.getReviews() != null ? product.getReviews().stream().map(r ->
                        ReviewResponseDTO.builder().userId(r.getUser().getId()).rating(r.getRating()).comment(r.getComment()).build()
                ).toList() : List.of())
                .build();
    }
}