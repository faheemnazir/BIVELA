package com.userRegistration.services;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class GeocodingService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper;

    public GeocodingService() {
        this.restTemplate = new RestTemplate();
        this.objectMapper = new ObjectMapper();
    }

    // Geocoding: Get Latitude and Longitude from an Address String
    public double[] getCoordinatesFromAddress(String address) {
        try {
            String encodedAddress = java.net.URLEncoder.encode(address, "UTF-8");
            String url = "https://nominatim.openstreetmap.org/search?q=" + encodedAddress + "&format=json&limit=1";

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.isArray() && !root.isEmpty()) {
                JsonNode locationNode = root.get(0);
                double lat = locationNode.get("lat").asDouble();
                double lon = locationNode.get("lon").asDouble();
                return new double[]{lat, lon};
            }
        } catch (Exception e) {
            System.err.println("Error fetching coordinates for address: " + address);
            e.printStackTrace();
        }
        return null;
    }

    // Reverse Geocoding: Get Address String from Latitude and Longitude
    public String getAddressFromCoordinates(Double lat, Double lon) {
        try {
            String url = "https://nominatim.openstreetmap.org/reverse?lat=" + lat + "&lon=" + lon + "&format=json";

            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            JsonNode root = objectMapper.readTree(response.getBody());

            if (root.has("display_name")) {
                return root.get("display_name").asText();
            }
        } catch (Exception e) {
            System.err.println("Error fetching address for coordinates: " + lat + ", " + lon);
            e.printStackTrace();
        }
        return null;
    }
}
