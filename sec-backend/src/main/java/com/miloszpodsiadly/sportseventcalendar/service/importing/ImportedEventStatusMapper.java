package com.miloszpodsiadly.sportseventcalendar.service.importing;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;

import java.util.Optional;

public interface ImportedEventStatusMapper {

    Optional<EventStatus> map(String externalStatus);
}
