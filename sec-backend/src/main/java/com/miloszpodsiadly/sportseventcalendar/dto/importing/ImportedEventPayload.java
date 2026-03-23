package com.miloszpodsiadly.sportseventcalendar.dto.importing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record ImportedEventPayload(
    @NotNull Integer season,
    @NotBlank String status,
    @NotBlank String timeVenueUTC,
    @NotNull LocalDate dateVenue,
    String stadium,
    @Valid ImportedTeamPayload homeTeam,
    @Valid ImportedTeamPayload awayTeam,
    @Valid ImportedResultPayload result,
    @Valid ImportedStagePayload stage,
    String group,
    String sport,
    String originCompetitionId,
    @NotBlank String originCompetitionName
) {
}
