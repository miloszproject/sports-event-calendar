package com.miloszpodsiadly.sportseventcalendar.dto.response;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record EventDetailResponse(
    Long id,
    String competitionName,
    String sport,
    String competitionCountryCode,
    Integer competitionLevel,
    String stageName,
    Integer season,
    EventStatus status,
    LocalDateTime startTimeUtc,
    LocalDate dateVenue,
    LocalTime timeVenueUtc,
    LocalTime timeVenueLocal,
    EventTeamResponse homeTeam,
    EventTeamResponse awayTeam,
    VenueResponse venue,
    Integer homeScore,
    Integer awayScore,
    String originCompetitionId,
    LocalDateTime createdAt,
    LocalDateTime updatedAt
) {
}
