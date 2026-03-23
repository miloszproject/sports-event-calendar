package com.miloszpodsiadly.sportseventcalendar.dto.response;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;

import java.time.LocalTime;

public record CalendarEventPreviewResponse(
    Long id,
    String competitionName,
    String stageName,
    EventStatus status,
    LocalTime kickoffTime,
    String homeTeamName,
    String awayTeamName
) {
}
