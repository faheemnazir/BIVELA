package com.userRegistration.DTO;

import lombok.Data;

@Data
public class CustomProductRequestDTO {
    private Long userId;
    private String size;
    private String color;
    private String designDescription;
    private String designImageUrl;
}
