package com.miloszpodsiadly.sportseventcalendar.service.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Sport;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import com.miloszpodsiadly.sportseventcalendar.dto.request.CreateEventRequest;
import com.miloszpodsiadly.sportseventcalendar.exception.ResourceNotFoundException;
import com.miloszpodsiadly.sportseventcalendar.mapper.EventMapper;
import com.miloszpodsiadly.sportseventcalendar.repository.EventRepository;
import com.miloszpodsiadly.sportseventcalendar.service.policy.EventStatusPolicy;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.CompetitionResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.SeasonResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.StageResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.TeamResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.VenueResolver;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.util.ReflectionTestUtils.setField;

class EventServiceImplTest {

    private final EventRepository eventRepository = mock(EventRepository.class);
    private final CompetitionResolver competitionResolver = mock(CompetitionResolver.class);
    private final SeasonResolver seasonResolver = mock(SeasonResolver.class);
    private final StageResolver stageResolver = mock(StageResolver.class);
    private final TeamResolver teamResolver = mock(TeamResolver.class);
    private final VenueResolver venueResolver = mock(VenueResolver.class);
    private final EventStatusPolicy eventStatusPolicy = mock(EventStatusPolicy.class);
    private final EventMapper eventMapper = new EventMapper();

    private final EventServiceImpl eventService = new EventServiceImpl(
        eventRepository,
        competitionResolver,
        seasonResolver,
        stageResolver,
        teamResolver,
        venueResolver,
        eventStatusPolicy,
        eventMapper
    );

    @Test
    void shouldRejectSameHomeAndAwayTeam() {
        CreateEventRequest request = new CreateEventRequest(
            "Austrian Bundesliga",
            "Football",
            "LEAGUE",
            "INTERNATIONAL",
            "Regular Season",
            "Red Bull Salzburg",
            "RBS",
            "AUT",
            "Red Bull Salzburg",
            "RBS",
            "AUT",
            "Red Bull Arena",
            "Salzburg",
            "AUT",
            "Europe/Vienna",
            2026,
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 7, 18, 16, 30),
            LocalDate.of(2026, 7, 18),
            LocalTime.of(18, 30),
            null,
            null,
            "ABL-01"
        );

        assertThatThrownBy(() -> eventService.createEvent(request))
            .isInstanceOf(IllegalArgumentException.class)
            .hasMessage("Home team and away team must be different");
    }

    @Test
    void shouldThrowWhenEventDoesNotExist() {
        when(eventRepository.findById(999L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> eventService.getEvent(999L))
            .isInstanceOf(ResourceNotFoundException.class)
            .hasMessage("Event 999 was not found");
    }

    @Test
    void shouldRefreshPersistedStatusWhenReadingEvents() {
        Sport sport = new Sport("football", "Football");
        Competition competition = new Competition("austrian-bundesliga-football", "Austrian Bundesliga", sport, "LEAGUE", "INTERNATIONAL", "AUT", 1, "ABL-01");
        Season season = new Season(competition, "2026/2027", 2026, 2027, false);
        Event event = new Event(
            competition,
            season,
            null,
            new Team("Red Bull Salzburg", "FC Red Bull Salzburg", "red-bull-salzburg", "RBS", "AUT"),
            new Team("SK Sturm Graz", "SK Puntigamer Sturm Graz", "sk-sturm-graz", "STU", "AUT"),
            null,
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 3, 19, 7, 0),
            LocalDate.of(2026, 3, 19),
            LocalTime.of(7, 0),
            null,
            null,
            null
        );

        when(eventRepository.findAll()).thenReturn(List.of(event));
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, LocalDateTime.of(2026, 3, 19, 7, 0)))
            .thenReturn(EventStatus.FINISHED);

        var events = eventService.getEvents();

        assertThat(events).hasSize(1);
        assertThat(events.getFirst().status()).isEqualTo(EventStatus.FINISHED);
        assertThat(event.getStatus()).isEqualTo(EventStatus.FINISHED);
    }

    @Test
    void shouldCreateEventUsingResolvedCatalogEntities() {
        CreateEventRequest request = new CreateEventRequest(
            "Austrian Bundesliga",
            "Football",
            "LEAGUE",
            "DOMESTIC",
            "Regular Season",
            "Red Bull Salzburg",
            "RBS",
            "AUT",
            "SK Sturm Graz",
            "STU",
            "AUT",
            "Red Bull Arena",
            "Salzburg",
            "AUT",
            "Europe/Vienna",
            2026,
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 7, 18, 16, 30),
            LocalDate.of(2026, 7, 18),
            LocalTime.of(18, 30),
            2,
            1,
            "ABL-01"
        );

        Sport sport = new Sport("football", "Football");
        Competition competition = new Competition("football:austrian-bundesliga", "Austrian Bundesliga", sport, "LEAGUE", "DOMESTIC", "AUT", 1, "ABL-01");
        Season season = new Season(competition, "2026/2027", 2026, 2027, false);
        Team homeTeam = new Team("Red Bull Salzburg", "FC Red Bull Salzburg", "red-bull-salzburg", "RBS", "AUT");
        Team awayTeam = new Team("SK Sturm Graz", "SK Sturm Graz", "sk-sturm-graz", "STU", "AUT");
        Venue venue = new Venue("Red Bull Arena", "Salzburg", "AUT", "Europe/Vienna");
        Event savedEvent = new Event(
            competition,
            season,
            null,
            homeTeam,
            awayTeam,
            venue,
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 7, 18, 16, 30),
            LocalDate.of(2026, 7, 18),
            LocalTime.of(16, 30),
            LocalTime.of(18, 30),
            2,
            1
        );
        setField(savedEvent, "id", 42L);
        setField(savedEvent, "createdAt", LocalDateTime.of(2026, 3, 22, 18, 0));
        setField(savedEvent, "updatedAt", LocalDateTime.of(2026, 3, 22, 18, 0));

        when(competitionResolver.resolve(any())).thenReturn(competition);
        when(seasonResolver.resolve(any())).thenReturn(season);
        when(stageResolver.resolve(any())).thenReturn(null);
        when(teamResolver.resolve(any())).thenReturn(homeTeam, awayTeam);
        when(venueResolver.resolve(any())).thenReturn(venue);
        when(eventStatusPolicy.resolve(EventStatus.SCHEDULED, LocalDateTime.of(2026, 7, 18, 16, 30))).thenReturn(EventStatus.SCHEDULED);
        when(eventRepository.save(any(Event.class))).thenReturn(savedEvent);

        var response = eventService.createEvent(request);

        assertThat(response.id()).isEqualTo(42L);
        assertThat(response.competitionName()).isEqualTo("Austrian Bundesliga");
        assertThat(response.sport()).isEqualTo("Football");
        assertThat(response.season()).isEqualTo(2026);
        assertThat(response.homeScore()).isEqualTo(2);
        assertThat(response.awayScore()).isEqualTo(1);
        assertThat(response.venue().name()).isEqualTo("Red Bull Arena");

        verify(competitionResolver).resolve(any());
        verify(seasonResolver).resolve(any());
        verify(stageResolver).resolve(any());
        verify(teamResolver, org.mockito.Mockito.times(2)).resolve(any());
        verify(venueResolver).resolve(any());
        verify(eventRepository).save(any(Event.class));
    }
}
