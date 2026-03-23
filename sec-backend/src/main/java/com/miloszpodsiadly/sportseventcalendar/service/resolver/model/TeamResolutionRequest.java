package com.miloszpodsiadly.sportseventcalendar.service.resolver.model;

public record TeamResolutionRequest(
    String name,
    String officialName,
    String slug,
    String shortName,
    String countryCode
) {
}
