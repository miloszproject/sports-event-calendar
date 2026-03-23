package com.miloszpodsiadly.sportseventcalendar.dto.response;

import java.time.LocalDate;
import java.util.List;

public record CalendarDayResponse(
    LocalDate date,
    int totalEvents,
    List<EventSummaryResponse> events
) {
}
