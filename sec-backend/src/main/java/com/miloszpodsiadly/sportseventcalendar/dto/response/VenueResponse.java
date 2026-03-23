package com.miloszpodsiadly.sportseventcalendar.dto.response;

public record VenueResponse(
    String name,
    String city,
    String countryCode,
    String timezone
) {
}
