package com.miloszpodsiadly.sportseventcalendar.dto.response;

public record EventTeamResponse(
    String name,
    String officialName,
    String slug,
    String shortName,
    String countryCode
) {
}
