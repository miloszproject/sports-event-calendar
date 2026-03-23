package com.miloszpodsiadly.sportseventcalendar.dto.importing;

public record ImportedStagePayload(
    String id,
    String name,
    Integer ordering
) {
}
