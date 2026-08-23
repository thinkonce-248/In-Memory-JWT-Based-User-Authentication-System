package com.example.machinetest.country;

import jakarta.servlet.http.HttpServletRequest;

public interface CountryDetectionService {

    String detectCountry(HttpServletRequest request);
}