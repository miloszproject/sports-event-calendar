package com.miloszpodsiadly.sportseventcalendar.dto.response;

public record ImportSkippedEventResponse(
    int inputIndex,
    String originCompetitionName,
    String reason
) {
}
