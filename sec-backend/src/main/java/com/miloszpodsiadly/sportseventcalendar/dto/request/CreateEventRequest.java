package com.miloszpodsiadly.sportseventcalendar.dto.request;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

public record CreateEventRequest(
    @NotBlank @Size(max = 160) String competitionName,
    @NotBlank @Size(max = 80) String sport,
    @NotBlank @Size(max = 30) String competitionType,
    @NotBlank @Size(max = 20) String scope,
    @Size(max = 120) String stageName,
    @NotBlank @Size(max = 160) String homeTeamName,
    @Size(max = 40) String homeTeamShortName,
    @Size(max = 3) String homeTeamCountryCode,
    @NotBlank @Size(max = 160) String awayTeamName,
    @Size(max = 40) String awayTeamShortName,
    @Size(max = 3) String awayTeamCountryCode,
    @NotBlank @Size(max = 160) String venueName,
    @NotBlank @Size(max = 120) String venueCity,
    @NotBlank @Size(max = 3) String venueCountryCode,
    @NotBlank @Size(max = 60) String venueTimezone,
    @NotNull @Min(2000) @Max(2100) Integer season,
    @NotNull EventStatus status,
    @NotNull LocalDateTime startTimeUtc,
    @NotNull LocalDate dateVenue,
    @NotNull LocalTime timeVenueLocal,
    Integer homeScore,
    Integer awayScore,
    @Size(max = 120) String originCompetitionId
) {
}
