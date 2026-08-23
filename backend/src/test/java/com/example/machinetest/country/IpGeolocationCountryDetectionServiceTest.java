package com.example.machinetest.country;

import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.http.HttpServletRequest;
import org.junit.jupiter.api.Test;
import org.springframework.web.client.RestClient;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class IpGeolocationCountryDetectionServiceTest {

    @Test
    void returnsUnknownForLocalhostWithoutCallingProvider() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("127.0.0.1");
        IpGeolocationCountryDetectionService service = serviceWithProvider("http://127.0.0.1:1/geo");

        assertEquals("UNKNOWN", service.detectCountry(request));
    }

    @Test
    void returnsUnknownWhenProviderFails() {
        HttpServletRequest request = mock(HttpServletRequest.class);
        when(request.getHeader("X-Forwarded-For")).thenReturn(null);
        when(request.getRemoteAddr()).thenReturn("8.8.8.8");
        IpGeolocationCountryDetectionService service = serviceWithProvider("http://127.0.0.1:1/geo");

        assertEquals("UNKNOWN", service.detectCountry(request));
    }

    private IpGeolocationCountryDetectionService serviceWithProvider(String providerUrl) {
        return new IpGeolocationCountryDetectionService(
                RestClient.builder(), new ObjectMapper(), providerUrl, "test-key");
    }
}