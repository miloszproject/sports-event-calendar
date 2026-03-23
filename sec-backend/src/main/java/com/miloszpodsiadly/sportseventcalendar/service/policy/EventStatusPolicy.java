package com.miloszpodsiadly.sportseventcalendar.service.policy;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;

import java.time.LocalDateTime;

public interface EventStatusPolicy {

    EventStatus resolve(EventStatus requestedStatus, LocalDateTime startTimeUtc);
}
