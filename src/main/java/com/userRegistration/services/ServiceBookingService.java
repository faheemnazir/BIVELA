package com.userRegistration.services;

import com.userRegistration.DTO.ServiceBookingDTO;
import com.userRegistration.models.ServiceBooking;
import com.userRegistration.models.User;
import com.userRegistration.repositories.ServiceBookingRepository;
import com.userRegistration.repositories.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ServiceBookingService {

    @Autowired
    private ServiceBookingRepository repository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private GeocodingService geocodingService;

    public ServiceBooking createBooking(ServiceBookingDTO dto) {
        User user = userRepository.findById(dto.getUserId())
                .orElseThrow(() -> new RuntimeException("User not found"));

        String address = dto.getAddress();
        Double latitude = dto.getLatitude();
        Double longitude = dto.getLongitude();
        if (address != null && !address.trim().isEmpty() && (latitude == null || longitude == null)) {
            double[] coords = geocodingService.getCoordinatesFromAddress(address);
            if (coords != null) {
                latitude = coords[0];
                longitude = coords[1];
            }
        }
        // If user uses current location (coordinates) but no address, fetch address from maps (Reverse Geocoding)
        else if (latitude != null && longitude != null && (address == null || address.trim().isEmpty())) {
            String fetchedAddress = geocodingService.getAddressFromCoordinates(latitude, longitude);
            if (fetchedAddress != null) {
                address = fetchedAddress;
            }
        }

        ServiceBooking booking = ServiceBooking.builder()
                .user(user)
                .serviceType(dto.getServiceType())
                .scheduledDate(dto.getScheduledDate())
                .address(address)
                .phoneNumber(dto.getPhoneNumber())
                .latitude(latitude)
                .longitude(longitude)
                .status("PENDING")
                .build();

        return repository.save(booking);
    }

    public List<ServiceBooking> getBookingsByUser(Long userId) {
        return repository.findByUserId(userId);
    }

    public List<ServiceBooking> getAllBookings() {
        return repository.findAll();
    }

    public ServiceBooking updateBookingStatus(Long bookingId, String status) {
        ServiceBooking booking = repository.findById(bookingId)
                .orElseThrow(() -> new RuntimeException("Booking not found"));
        booking.setStatus(status);
        return repository.save(booking);
    }
}
