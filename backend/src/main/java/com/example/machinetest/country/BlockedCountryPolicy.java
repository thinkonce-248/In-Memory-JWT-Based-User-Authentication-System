package com.example.machinetest.country;

import java.util.Arrays;
import java.util.Locale;
import java.util.Set;
import java.util.stream.Collectors;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class BlockedCountryPolicy {

    private final Set<String> blockedCountries;

    public BlockedCountryPolicy(@Value("${blocked.countries:SY,AF,IR}") String blockedCountries) {
        this.blockedCountries = Arrays.stream(blockedCountries.split(","))
                .map(country -> country.trim().toUpperCase(Locale.ROOT))
                .filter(country -> !country.isBlank())
                .collect(Collectors.toUnmodifiableSet());
    }

    public boolean isBlocked(String countryCode) {
        return countryCode != null && blockedCountries.contains(countryCode.trim().toUpperCase(Locale.ROOT));
    }
}