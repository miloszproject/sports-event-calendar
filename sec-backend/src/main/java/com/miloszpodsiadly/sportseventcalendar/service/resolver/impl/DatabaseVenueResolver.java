package com.miloszpodsiadly.sportseventcalendar.service.resolver.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.repository.VenueRepository;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.VenueResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.VenueResolver;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class DatabaseVenueResolver implements VenueResolver {

    private final VenueRepository venueRepository;

    public DatabaseVenueResolver(VenueRepository venueRepository) {
        this.venueRepository = venueRepository;
    }

    @Override
    public Venue resolve(VenueResolutionRequest request) {
        if (request == null || trimToNull(request.name()) == null) {
            return null;
        }

        String venueName = request.name().trim();
        return venueRepository.findByNameIgnoreCase(venueName)
            .orElseGet(() -> venueRepository.save(new Venue(
                venueName,
                trimToDefault(request.city(), "Unknown"),
                normalizeCountryCode(trimToDefault(request.countryCode(), "UNK")),
                trimToDefault(request.timezone(), "UTC")
            )));
    }

    private String normalizeCountryCode(String countryCode) {
        return countryCode.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToDefault(String value, String defaultValue) {
        String trimmed = trimToNull(value);
        return trimmed == null ? defaultValue : trimmed;
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
