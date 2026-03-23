package com.miloszpodsiadly.sportseventcalendar.service.resolver.model;

public record VenueResolutionRequest(
    String name,
    String city,
    String countryCode,
    String timezone
) {
}
