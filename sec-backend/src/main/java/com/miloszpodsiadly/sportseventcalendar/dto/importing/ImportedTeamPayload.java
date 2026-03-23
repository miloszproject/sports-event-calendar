package com.miloszpodsiadly.sportseventcalendar.dto.importing;

public record ImportedTeamPayload(
    String name,
    String officialName,
    String slug,
    String abbreviation,
    String teamCountryCode,
    Integer stagePosition
) {
}
