package com.miloszpodsiadly.sportseventcalendar.dto.importing;

public record ImportedResultPayload(
    Integer homeGoals,
    Integer awayGoals,
    String winner,
    String winnerId,
    String message,
    Object goals,
    Object yellowCards,
    Object secondYellowCards,
    Object directRedCards,
    Object scoreByPeriods
) {
}
