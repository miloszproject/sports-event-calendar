package com.miloszpodsiadly.sportseventcalendar.service.importing;

import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedEventPayload;

import java.util.Optional;

public interface CompetitionSportResolver {

    Optional<String> resolveSport(ImportedEventPayload payload);
}
