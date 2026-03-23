package com.miloszpodsiadly.sportseventcalendar.service.importing.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import org.junit.jupiter.api.Test;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class DefaultImportedEventStatusMapperTest {

    private final DefaultImportedEventStatusMapper mapper = new DefaultImportedEventStatusMapper();

    @Test
    void shouldMapPlayedToFinished() {
        assertThat(mapper.map("played")).contains(EventStatus.FINISHED);
    }

    @Test
    void shouldReturnEmptyForUnknownStatus() {
        assertThat(mapper.map("pending-confirmation")).isEqualTo(Optional.empty());
    }
}
