package com.miloszpodsiadly.sportseventcalendar.dto.importing;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.util.List;

public record ImportEventsRequest(
    @NotNull @Valid List<ImportedEventPayload> data
) {
}
