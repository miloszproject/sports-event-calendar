package com.miloszpodsiadly.sportseventcalendar.dto.response;

import java.util.List;

public record ImportEventsResponse(
    int importedCount,
    int skippedCount,
    List<Long> importedEventIds,
    List<ImportSkippedEventResponse> skippedEvents
) {
}
