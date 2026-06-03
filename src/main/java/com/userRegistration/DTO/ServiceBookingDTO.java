package com.userRegistration.DTO;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class ServiceBookingDTO {
    private Long userId;
    private String serviceType;
    private LocalDateTime scheduledDate;
    private String address;
    private String phoneNumber;
    private Double latitude;
    private Double longitude;
}
