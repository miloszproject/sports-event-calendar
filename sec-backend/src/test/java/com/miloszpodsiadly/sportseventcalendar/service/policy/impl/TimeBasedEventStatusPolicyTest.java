package com.miloszpodsiadly.sportseventcalendar.service.policy.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;

class TimeBasedEventStatusPolicyTest {

    private final Clock fixedClock = Clock.fixed(Instant.parse("2026-03-19T12:00:00Z"), ZoneOffset.UTC);
    private final TimeBasedEventStatusPolicy policy = new TimeBasedEventStatusPolicy(fixedClock, 3);

    @Test
    void shouldReturnScheduledForFutureEvent() {
        assertThat(policy.resolve(EventStatus.SCHEDULED, LocalDateTime.of(2026, 3, 19, 14, 0)))
            .isEqualTo(EventStatus.SCHEDULED);
    }

    @Test
    void shouldReturnLiveWithinLiveWindow() {
        assertThat(policy.resolve(EventStatus.SCHEDULED, LocalDateTime.of(2026, 3, 19, 10, 30)))
            .isEqualTo(EventStatus.LIVE);
    }

    @Test
    void shouldReturnFinishedForPastEventOutsideLiveWindow() {
        assertThat(policy.resolve(EventStatus.SCHEDULED, LocalDateTime.of(2026, 3, 19, 7, 0)))
            .isEqualTo(EventStatus.FINISHED);
    }

    @Test
    void shouldPreserveCancelledStatus() {
        assertThat(policy.resolve(EventStatus.CANCELLED, LocalDateTime.of(2026, 3, 19, 7, 0)))
            .isEqualTo(EventStatus.CANCELLED);
    }
}
