package com.miloszpodsiadly.sportseventcalendar.service.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Sport;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import com.miloszpodsiadly.sportseventcalendar.mapper.EventMapper;
import com.miloszpodsiadly.sportseventcalendar.repository.EventRepository;
import com.miloszpodsiadly.sportseventcalendar.service.policy.EventStatusPolicy;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;

class CalendarServiceImplTest {

    private final EventRepository eventRepository = mock(EventRepository.class);
    private final EventStatusPolicy eventStatusPolicy = mock(EventStatusPolicy.class);
    private final CalendarServiceImpl service = new CalendarServiceImpl(eventRepository, eventStatusPolicy, new EventMapper());

    @Test
    void shouldFilterDayViewBySportCompetitionAndSeason() {
        Event matchingEvent = event(
            1L,
            "Premier League",
            "Football",
            2026,
            LocalDate.of(2026, 9, 12),
            LocalTime.of(13, 30),
            LocalTime.of(12, 30)
        );
        Event otherSportEvent = event(
            2L,
            "NBA",
            "Basketball",
            2026,
            LocalDate.of(2026, 9, 12),
            LocalTime.of(20, 0),
            LocalTime.of(19, 0)
        );
        Event otherCompetitionEvent = event(
            3L,
            "La Liga",
            "Football",
            2026,
            LocalDate.of(2026, 9, 12),
            LocalTime.of(18, 0),
            LocalTime.of(17, 0)
        );

        when(eventRepository.findCalendarEventsInRange(LocalDate.of(2026, 9, 12), LocalDate.of(2026, 9, 12)))
            .thenReturn(List.of(otherSportEvent, matchingEvent, otherCompetitionEvent));
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, matchingEvent.getStartTimeUtc())).thenReturn(EventStatus.SCHEDULED);
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, otherSportEvent.getStartTimeUtc())).thenReturn(EventStatus.SCHEDULED);
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, otherCompetitionEvent.getStartTimeUtc())).thenReturn(EventStatus.SCHEDULED);

        var response = service.getDay(LocalDate.of(2026, 9, 12), "Football", "Premier League", 2026);

        assertThat(response.totalEvents()).isEqualTo(1);
        assertThat(response.events()).hasSize(1);
        assertThat(response.events().getFirst().competitionName()).isEqualTo("Premier League");
    }

    @Test
    void shouldBuildMonthSummaryWithTwoEarliestPreviewsPerDay() {
        Event first = event(10L, "Premier League", "Football", 2026, LocalDate.of(2026, 9, 12), LocalTime.of(11, 0), LocalTime.of(10, 0));
        Event second = event(11L, "Premier League", "Football", 2026, LocalDate.of(2026, 9, 12), LocalTime.of(14, 0), LocalTime.of(13, 0));
        Event third = event(12L, "Premier League", "Football", 2026, LocalDate.of(2026, 9, 12), LocalTime.of(18, 0), LocalTime.of(17, 0));

        when(eventRepository.findCalendarEventsInRange(LocalDate.of(2026, 9, 1), LocalDate.of(2026, 9, 30)))
            .thenReturn(List.of(third, first, second));
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, first.getStartTimeUtc())).thenReturn(EventStatus.SCHEDULED);
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, second.getStartTimeUtc())).thenReturn(EventStatus.SCHEDULED);
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, third.getStartTimeUtc())).thenReturn(EventStatus.SCHEDULED);

        var response = service.getMonth(2026, 9, null, null, null);

        assertThat(response.days()).hasSize(1);
        assertThat(response.days().getFirst().eventCount()).isEqualTo(3);
        assertThat(response.days().getFirst().previews()).hasSize(2);
        assertThat(response.days().getFirst().previews().get(0).id()).isEqualTo(10L);
        assertThat(response.days().getFirst().previews().get(1).id()).isEqualTo(11L);
    }

    private Event event(Long id, String competitionName, String sportName, Integer seasonYear, LocalDate date, LocalTime localKickoff, LocalTime utcKickoff) {
        Sport sport = new Sport(sportName.toLowerCase().replace(' ', '-'), sportName);
        Competition competition = new Competition(
            sportName.toLowerCase().replace(' ', '-') + ":" + competitionName.toLowerCase().replace(' ', '-'),
            competitionName,
            sport,
            "LEAGUE",
            "INTERNATIONAL",
            null
        );
        Season season = new Season(competition, seasonYear + "/" + (seasonYear + 1), seasonYear, seasonYear + 1, false);
        Event event = new Event(
            competition,
            season,
            null,
            new Team("Home Team " + id, null, "home-" + id, "H" + id, "POL"),
            new Team("Away Team " + id, null, "away-" + id, "A" + id, "POL"),
            new Venue("Venue " + id, "City " + id, "POL", "Europe/Warsaw"),
            EventStatus.SCHEDULED,
            LocalDateTime.of(date, utcKickoff),
            date,
            utcKickoff,
            localKickoff,
            null,
            null
        );
        ReflectionTestUtils.setField(event, "id", id);
        return event;
    }
}
