package com.example.machinetest.country;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import java.net.InetAddress;
import java.net.URI;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;
import org.springframework.web.util.UriComponentsBuilder;

@Service
public class IpGeolocationCountryDetectionService implements CountryDetectionService {

    private static final String UNKNOWN_COUNTRY = "UNKNOWN";

    private final RestClient restClient;
    private final ObjectMapper objectMapper;
    private final String providerUrl;
    private final String apiKey;

    public IpGeolocationCountryDetectionService(
            RestClient.Builder restClientBuilder,
            ObjectMapper objectMapper,
            @Value("${geolocation.provider-url:}") String providerUrl,
            @Value("${geolocation.api-key:}") String apiKey) {
        this.restClient = restClientBuilder.build();
        this.objectMapper = objectMapper;
        this.providerUrl = providerUrl;
        this.apiKey = apiKey;
    }

    @Override
    public String detectCountry(HttpServletRequest request) {
        String clientIp = resolveClientIp(request);
        if (clientIp == null || isLocalAddress(clientIp) || providerUrl.isBlank()) {
            return UNKNOWN_COUNTRY;
        }

        try {
            URI providerUri = UriComponentsBuilder.fromUriString(providerUrl)
                    .queryParam("ip", clientIp)
                    .build()
                    .encode()
                    .toUri();
            String response = restClient.get()
                    .uri(providerUri)
                    .header(HttpHeaders.AUTHORIZATION, apiKey.isBlank() ? "" : "Bearer " + apiKey)
                    .retrieve()
                    .body(String.class);
            return extractCountryCode(response);
        } catch (Exception exception) {
            return UNKNOWN_COUNTRY;
        }
    }

    private String resolveClientIp(HttpServletRequest request) {
        String forwardedFor = request.getHeader("X-Forwarded-For");
        if (forwardedFor != null && !forwardedFor.isBlank()) {
            return forwardedFor.split(",")[0].trim();
        }
        return request.getRemoteAddr();
    }

    private boolean isLocalAddress(String ipAddress) {
        try {
            InetAddress address = InetAddress.getByName(ipAddress);
            return address.isLoopbackAddress() || address.isAnyLocalAddress() || address.isSiteLocalAddress();
        } catch (Exception exception) {
            return false;
        }
    }

    private String extractCountryCode(String response) {
        try {
            JsonNode json = objectMapper.readTree(response);
            String countryCode = firstText(json, "countryCode", "country_code", "country");
            return countryCode == null || countryCode.isBlank()
                    ? UNKNOWN_COUNTRY
                    : countryCode.trim().toUpperCase();
        } catch (Exception exception) {
            return UNKNOWN_COUNTRY;
        }
    }

    private String firstText(JsonNode json, String... fieldNames) {
        for (String fieldName : fieldNames) {
            JsonNode field = json.get(fieldName);
            if (field != null && field.isTextual()) {
                return field.textValue();
            }
        }
        return null;
    }
}