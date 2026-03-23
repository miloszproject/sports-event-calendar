package com.miloszpodsiadly.sportseventcalendar.service.resolver.model;

public record CompetitionResolutionRequest(
    String name,
    String sport,
    String competitionType,
    String scope,
    String originCompetitionId
) {
}
