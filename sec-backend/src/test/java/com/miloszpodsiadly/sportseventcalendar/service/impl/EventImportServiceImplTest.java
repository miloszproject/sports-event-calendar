package com.miloszpodsiadly.sportseventcalendar.service.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Sport;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Stage;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.dto.response.ImportSkippedEventResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportEventsRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedEventPayload;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedStagePayload;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedTeamPayload;
import com.miloszpodsiadly.sportseventcalendar.repository.EventRepository;
import com.miloszpodsiadly.sportseventcalendar.service.importing.CompetitionSportResolver;
import com.miloszpodsiadly.sportseventcalendar.service.importing.ImportedEventStatusMapper;
import com.miloszpodsiadly.sportseventcalendar.service.policy.EventStatusPolicy;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.CompetitionResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.SeasonResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.StageResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.TeamResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.VenueResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.CompetitionResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.SeasonResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.StageResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.TeamResolutionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus.SCHEDULED;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.mockito.ArgumentMatchers.argThat;

class EventImportServiceImplTest {

    private final EventRepository eventRepository = mock(EventRepository.class);
    private final CompetitionResolver competitionResolver = mock(CompetitionResolver.class);
    private final SeasonResolver seasonResolver = mock(SeasonResolver.class);
    private final StageResolver stageResolver = mock(StageResolver.class);
    private final TeamResolver teamResolver = mock(TeamResolver.class);
    private final VenueResolver venueResolver = mock(VenueResolver.class);
    private final ImportedEventStatusMapper statusMapper = mock(ImportedEventStatusMapper.class);
    private final CompetitionSportResolver competitionSportResolver = mock(CompetitionSportResolver.class);
    private final EventStatusPolicy eventStatusPolicy = mock(EventStatusPolicy.class);

    private final EventImportServiceImpl service = new EventImportServiceImpl(
        eventRepository,
        competitionResolver,
        seasonResolver,
        stageResolver,
        teamResolver,
        venueResolver,
        statusMapper,
        competitionSportResolver,
        eventStatusPolicy
    );

    @Test
    void shouldResolveSharedReferencesOnceAndDeduplicateWithinImportBatch() {
        ImportedEventPayload firstPayload = new ImportedEventPayload(
            2025,
            "SCHEDULED",
            "17:45:00",
            LocalDate.of(2026, 3, 20),
            "National Stadium",
            new ImportedTeamPayload("Home FC", "Home FC", "home-fc", "HOM", "POL", null),
            new ImportedTeamPayload("Away FC", "Away FC", "away-fc", "AWY", "POL", null),
            null,
            new ImportedStagePayload("r16", "Round of 16", 1),
            null,
            null,
            "provider:uel",
            "UEFA Europa League"
        );
        ImportedEventPayload duplicatePayload = new ImportedEventPayload(
            2025,
            "SCHEDULED",
            "17:45:00",
            LocalDate.of(2026, 3, 20),
            "National Stadium",
            new ImportedTeamPayload("Home FC", "Home FC", "home-fc", "HOM", "POL", null),
            new ImportedTeamPayload("Away FC", "Away FC", "away-fc", "AWY", "POL", null),
            null,
            new ImportedStagePayload("r16", "Round of 16", 1),
            null,
            null,
            "provider:uel",
            "UEFA Europa League"
        );

        Sport sport = new Sport("football", "Football");
        Competition competition = new Competition("football:uefa-europa-league", "UEFA Europa League", sport, "LEAGUE", "INTERNATIONAL", null, null, "provider:uel");
        Season season = new Season(competition, "2025/2026", 2025, 2026, false);
        Stage stage = new Stage(season, "Round of 16", "r16", 1);
        Team homeTeam = new Team("Home FC", "Home FC", "home-fc", "HOM", "POL");
        Team awayTeam = new Team("Away FC", "Away FC", "away-fc", "AWY", "POL");

        ReflectionTestUtils.setField(competition, "id", 10L);
        ReflectionTestUtils.setField(season, "id", 11L);
        ReflectionTestUtils.setField(stage, "id", 12L);
        ReflectionTestUtils.setField(homeTeam, "id", 13L);
        ReflectionTestUtils.setField(awayTeam, "id", 14L);

        when(competitionSportResolver.resolveSport(any(ImportedEventPayload.class))).thenReturn(Optional.of("Football"));
        when(competitionResolver.resolve(any(CompetitionResolutionRequest.class))).thenReturn(competition);
        when(seasonResolver.resolve(any(SeasonResolutionRequest.class))).thenReturn(season);
        when(stageResolver.resolve(any(StageResolutionRequest.class))).thenReturn(stage);
        when(teamResolver.resolve(any(TeamResolutionRequest.class))).thenReturn(homeTeam, awayTeam);
        when(statusMapper.map("SCHEDULED")).thenReturn(Optional.of(SCHEDULED));
        when(eventStatusPolicy.resolve(SCHEDULED, LocalDateTime.of(2026, 3, 20, 17, 45))).thenReturn(SCHEDULED);
        when(eventRepository.findCalendarEventsInRange(LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 20))).thenReturn(List.of());
        when(eventRepository.saveAll(any())).thenAnswer(invocation -> {
            @SuppressWarnings("unchecked")
            List<Event> events = (List<Event>) invocation.getArgument(0);
            long id = 100L;
            for (Event event : events) {
                ReflectionTestUtils.setField(event, "id", id++);
            }
            return events;
        });

        var response = service.importEvents(new ImportEventsRequest(List.of(firstPayload, duplicatePayload)));

        assertThat(response.importedCount()).isEqualTo(1);
        assertThat(response.skippedCount()).isEqualTo(1);
        assertThat(response.importedEventIds()).containsExactly(100L);
        assertThat(response.skippedEvents()).containsExactly(new ImportSkippedEventResponse(
            2,
            "UEFA Europa League",
            "Duplicate event in import batch or existing calendar range."
        ));
        verify(eventRepository).findCalendarEventsInRange(LocalDate.of(2026, 3, 20), LocalDate.of(2026, 3, 20));
        verify(eventRepository).saveAll(any());
        verify(eventRepository, never()).existsImportedEvent(any(), any(), any(), any(), any());
        verify(competitionResolver, times(1)).resolve(any(CompetitionResolutionRequest.class));
        verify(seasonResolver, times(1)).resolve(any(SeasonResolutionRequest.class));
        verify(stageResolver, times(1)).resolve(any(StageResolutionRequest.class));
        verify(teamResolver, times(2)).resolve(any(TeamResolutionRequest.class));
    }

    @Test
    void shouldPreferExplicitSportFromImportPayloadOverKeywordInference() {
        ImportedEventPayload payload = new ImportedEventPayload(
            2026,
            "SCHEDULED",
            "19:00:00",
            LocalDate.of(2026, 4, 10),
            "National Stadium",
            new ImportedTeamPayload("Legia Warszawa", "Legia Warszawa", "legia-warszawa", "LEG", "POL", null),
            new ImportedTeamPayload("Lech Poznan", "Lech Poznan", "lech-poznan", "LPO", "POL", null),
            null,
            new ImportedStagePayload("round-1", "Round 1", 1),
            null,
            "Football",
            "custom:league",
            "Completely Custom League Name"
        );

        Sport sport = new Sport("football", "Football");
        Competition competition = new Competition("football:completely-custom-league-name", "Completely Custom League Name", sport, "LEAGUE", "INTERNATIONAL", null, null, "custom:league");
        Season season = new Season(competition, "2026/2027", 2026, 2027, false);
        Stage stage = new Stage(season, "Round 1", "round-1", 1);
        Team homeTeam = new Team("Legia Warszawa", "Legia Warszawa", "legia-warszawa", "LEG", "POL");
        Team awayTeam = new Team("Lech Poznan", "Lech Poznan", "lech-poznan", "LPO", "POL");

        ReflectionTestUtils.setField(competition, "id", 20L);
        ReflectionTestUtils.setField(season, "id", 21L);
        ReflectionTestUtils.setField(stage, "id", 22L);
        ReflectionTestUtils.setField(homeTeam, "id", 23L);
        ReflectionTestUtils.setField(awayTeam, "id", 24L);

        when(competitionResolver.resolve(any(CompetitionResolutionRequest.class))).thenReturn(competition);
        when(seasonResolver.resolve(any(SeasonResolutionRequest.class))).thenReturn(season);
        when(stageResolver.resolve(any(StageResolutionRequest.class))).thenReturn(stage);
        when(teamResolver.resolve(any(TeamResolutionRequest.class))).thenReturn(homeTeam, awayTeam);
        when(statusMapper.map("SCHEDULED")).thenReturn(Optional.of(SCHEDULED));
        when(eventStatusPolicy.resolve(SCHEDULED, LocalDateTime.of(2026, 4, 10, 19, 0))).thenReturn(SCHEDULED);
        when(eventRepository.findCalendarEventsInRange(LocalDate.of(2026, 4, 10), LocalDate.of(2026, 4, 10))).thenReturn(List.of());
        when(eventRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.importEvents(new ImportEventsRequest(List.of(payload)));

        assertThat(response.importedCount()).isEqualTo(1);
        verify(competitionSportResolver, never()).resolveSport(any(ImportedEventPayload.class));
        verify(competitionResolver).resolve(argThat(request ->
            request.name().equals("Completely Custom League Name") && request.sport().equals("Football")
        ));
    }

    @Test
    void shouldCanonicalizeExplicitSportBeforeResolvingCompetition() {
        ImportedEventPayload payload = new ImportedEventPayload(
            2026,
            "SCHEDULED",
            "19:00:00",
            LocalDate.of(2026, 4, 10),
            "National Stadium",
            new ImportedTeamPayload("Legia Warszawa", "Legia Warszawa", "legia-warszawa", "LEG", "POL", null),
            new ImportedTeamPayload("Lech Poznan", "Lech Poznan", "lech-poznan", "LPO", "POL", null),
            null,
            new ImportedStagePayload("round-1", "Round 1", 1),
            null,
            "ice hockey",
            "custom:league",
            "Completely Custom League Name"
        );

        Sport sport = new Sport("ice-hockey", "Ice Hockey");
        Competition competition = new Competition("ice-hockey:completely-custom-league-name", "Completely Custom League Name", sport, "LEAGUE", "INTERNATIONAL", null, null, "custom:league");
        Season season = new Season(competition, "2026/2027", 2026, 2027, false);
        Stage stage = new Stage(season, "Round 1", "round-1", 1);
        Team homeTeam = new Team("Legia Warszawa", "Legia Warszawa", "legia-warszawa", "LEG", "POL");
        Team awayTeam = new Team("Lech Poznan", "Lech Poznan", "lech-poznan", "LPO", "POL");

        ReflectionTestUtils.setField(competition, "id", 20L);
        ReflectionTestUtils.setField(season, "id", 21L);
        ReflectionTestUtils.setField(stage, "id", 22L);
        ReflectionTestUtils.setField(homeTeam, "id", 23L);
        ReflectionTestUtils.setField(awayTeam, "id", 24L);

        when(competitionResolver.resolve(any(CompetitionResolutionRequest.class))).thenReturn(competition);
        when(seasonResolver.resolve(any(SeasonResolutionRequest.class))).thenReturn(season);
        when(stageResolver.resolve(any(StageResolutionRequest.class))).thenReturn(stage);
        when(teamResolver.resolve(any(TeamResolutionRequest.class))).thenReturn(homeTeam, awayTeam);
        when(statusMapper.map("SCHEDULED")).thenReturn(Optional.of(SCHEDULED));
        when(eventStatusPolicy.resolve(SCHEDULED, LocalDateTime.of(2026, 4, 10, 19, 0))).thenReturn(SCHEDULED);
        when(eventRepository.findCalendarEventsInRange(LocalDate.of(2026, 4, 10), LocalDate.of(2026, 4, 10))).thenReturn(List.of());
        when(eventRepository.saveAll(any())).thenAnswer(invocation -> invocation.getArgument(0));

        var response = service.importEvents(new ImportEventsRequest(List.of(payload)));

        assertThat(response.importedCount()).isEqualTo(1);
        verify(competitionResolver).resolve(argThat(request ->
            request.name().equals("Completely Custom League Name") && request.sport().equals("Ice Hockey")
        ));
    }
}
