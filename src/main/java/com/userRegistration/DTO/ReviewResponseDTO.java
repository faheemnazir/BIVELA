package com.userRegistration.DTO;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class ReviewResponseDTO {
    private Long userId;
    private Integer rating;
    private String comment;
}