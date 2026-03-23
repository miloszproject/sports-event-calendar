package com.miloszpodsiadly.sportseventcalendar.service.policy.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import com.miloszpodsiadly.sportseventcalendar.service.policy.EventStatusPolicy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Clock;
import java.time.LocalDateTime;

@Component
public class TimeBasedEventStatusPolicy implements EventStatusPolicy {

    private final Clock clock;
    private final long liveWindowHours;

    public TimeBasedEventStatusPolicy(
        Clock clock,
        @Value("${app.event.live-window-hours:3}") long liveWindowHours
    ) {
        this.clock = clock;
        this.liveWindowHours = liveWindowHours;
    }

    @Override
    public EventStatus resolve(EventStatus requestedStatus, LocalDateTime startTimeUtc) {
        if (requestedStatus == EventStatus.CANCELLED || requestedStatus == EventStatus.POSTPONED) {
            return requestedStatus;
        }

        LocalDateTime now = LocalDateTime.now(clock);
        if (startTimeUtc.isAfter(now)) {
            return EventStatus.SCHEDULED;
        }
        if (startTimeUtc.plusHours(liveWindowHours).isAfter(now)) {
            return EventStatus.LIVE;
        }
        return EventStatus.FINISHED;
    }
}
