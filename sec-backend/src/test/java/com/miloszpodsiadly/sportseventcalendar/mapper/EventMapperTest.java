package com.miloszpodsiadly.sportseventcalendar.mapper;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Sport;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Stage;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

class EventMapperTest {

    private final EventMapper eventMapper = new EventMapper();

    @Test
    void shouldMapEventIntoSummaryResponse() {
        Sport sport = new Sport("football", "Football");
        Competition competition = new Competition("football:bundesliga", "Austrian Bundesliga", sport, "LEAGUE", "INTERNATIONAL", "AUT", 1, "ABL-01");
        Season season = new Season(competition, "2026/2027", 2026, 2027, false);
        Event event = new Event(
            competition,
            season,
            new Stage(season, "Regular Season", "ROUND OF 16", 4),
            new Team("Red Bull Salzburg", "Red Bull Salzburg", "red-bull-salzburg", "RBS", "AUT"),
            new Team("SK Sturm Graz", "SK Sturm Graz", "sk-sturm-graz", "STU", "AUT"),
            new Venue("Red Bull Arena", "Salzburg", "AUT", "Europe/Vienna"),
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 7, 18, 16, 30),
            LocalDate.of(2026, 7, 18),
            LocalTime.of(16, 30),
            LocalTime.of(18, 30),
            null,
            null
        );

        var response = eventMapper.toSummary(event);

        assertThat(response.competitionName()).isEqualTo("Austrian Bundesliga");
        assertThat(response.sport()).isEqualTo("Football");
        assertThat(response.competitionCountryCode()).isEqualTo("AUT");
        assertThat(response.competitionLevel()).isEqualTo(1);
        assertThat(response.season()).isEqualTo(2026);
        assertThat(response.homeTeam().name()).isEqualTo("Red Bull Salzburg");
        assertThat(response.venue().timezone()).isEqualTo("Europe/Vienna");
    }
}
