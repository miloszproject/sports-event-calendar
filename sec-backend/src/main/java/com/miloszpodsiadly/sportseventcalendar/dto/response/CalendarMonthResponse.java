package com.miloszpodsiadly.sportseventcalendar.dto.response;

import java.util.List;

public record CalendarMonthResponse(
    int year,
    int month,
    List<CalendarDaySummaryResponse> days
) {
}
