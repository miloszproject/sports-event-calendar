package com.miloszpodsiadly.sportseventcalendar;

import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class SportsEventCalendarApplicationTests {

    @Test
    void shouldExposeApplicationClass() {
        assertThat(SportsEventCalendarApplication.class.getSimpleName()).isEqualTo("SportsEventCalendarApplication");
    }
}
