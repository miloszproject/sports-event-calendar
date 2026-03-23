package com.miloszpodsiadly.sportseventcalendar.service.importing.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import com.miloszpodsiadly.sportseventcalendar.service.importing.ImportedEventStatusMapper;
import org.springframework.stereotype.Component;

import java.util.Locale;
import java.util.Map;
import java.util.Optional;

@Component
public class DefaultImportedEventStatusMapper implements ImportedEventStatusMapper {

    private static final Map<String, EventStatus> STATUS_MAPPINGS = Map.ofEntries(
        Map.entry("played", EventStatus.FINISHED),
        Map.entry("finished", EventStatus.FINISHED),
        Map.entry("scheduled", EventStatus.SCHEDULED),
        Map.entry("live", EventStatus.LIVE),
        Map.entry("inplay", EventStatus.LIVE),
        Map.entry("in-play", EventStatus.LIVE),
        Map.entry("postponed", EventStatus.POSTPONED),
        Map.entry("cancelled", EventStatus.CANCELLED),
        Map.entry("canceled", EventStatus.CANCELLED)
    );

    @Override
    public Optional<EventStatus> map(String externalStatus) {
        if (externalStatus == null || externalStatus.isBlank()) {
            return Optional.empty();
        }
        return Optional.ofNullable(STATUS_MAPPINGS.get(externalStatus.trim().toLowerCase(Locale.ROOT)));
    }
}
