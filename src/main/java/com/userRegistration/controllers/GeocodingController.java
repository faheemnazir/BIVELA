package com.userRegistration.controllers;

import com.userRegistration.services.GeocodingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api/geocoding")
@RequiredArgsConstructor
public class GeocodingController {

    private final GeocodingService geocodingService;

    @GetMapping("/reverse")
    public ResponseEntity<?> getAddressFromCoords(@RequestParam Double lat, @RequestParam Double lon) {
        String address = geocodingService.getAddressFromCoordinates(lat, lon);
        if (address != null) {
            return ResponseEntity.ok(Map.of("address", address));
        }
        return ResponseEntity.badRequest().body("Could not fetch address");
    }

    @GetMapping("/forward")
    public ResponseEntity<?> getCoordsFromAddress(@RequestParam String address) {
        double[] coords = geocodingService.getCoordinatesFromAddress(address);
        if (coords != null) {
            return ResponseEntity.ok(Map.of("lat", coords[0], "lon", coords[1]));
        }
        return ResponseEntity.badRequest().body("Could not fetch coordinates");
    }
}
