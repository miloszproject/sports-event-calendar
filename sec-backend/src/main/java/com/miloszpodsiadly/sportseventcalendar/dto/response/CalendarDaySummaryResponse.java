package com.miloszpodsiadly.sportseventcalendar.dto.response;

import java.time.LocalDate;
import java.util.List;

public record CalendarDaySummaryResponse(
    LocalDate date,
    int eventCount,
    List<CalendarEventPreviewResponse> previews
) {
}
