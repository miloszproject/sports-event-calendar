package com.miloszpodsiadly.sportseventcalendar.service.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Stage;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportEventsRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedEventPayload;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedTeamPayload;
import com.miloszpodsiadly.sportseventcalendar.dto.response.ImportEventsResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.ImportSkippedEventResponse;
import com.miloszpodsiadly.sportseventcalendar.repository.EventRepository;
import com.miloszpodsiadly.sportseventcalendar.service.EventImportService;
import com.miloszpodsiadly.sportseventcalendar.service.importing.CompetitionSportResolver;
import com.miloszpodsiadly.sportseventcalendar.service.importing.ImportedEventStatusMapper;
import com.miloszpodsiadly.sportseventcalendar.service.policy.EventStatusPolicy;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.CompetitionResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.SeasonResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.StageResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.TeamResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.VenueResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.CompetitionResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.SeasonResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.StageResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.TeamResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.VenueResolver;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.Optional;
import java.util.Locale;

@Service
@Transactional
public class EventImportServiceImpl implements EventImportService {

    private static final String IMPORT_DEFAULT_COMPETITION_TYPE = "LEAGUE";
    private static final String IMPORT_DEFAULT_COMPETITION_SCOPE = "INTERNATIONAL";
    private static final Map<String, String> SPORT_CANONICAL_NAMES = Map.ofEntries(
        Map.entry("football", "Football"),
        Map.entry("soccer", "Football"),
        Map.entry("basketball", "Basketball"),
        Map.entry("tennis", "Tennis"),
        Map.entry("ice hockey", "Ice Hockey"),
        Map.entry("hockey", "Ice Hockey"),
        Map.entry("volleyball", "Volleyball"),
        Map.entry("handball", "Handball"),
        Map.entry("rugby union", "Rugby Union"),
        Map.entry("rugby", "Rugby Union"),
        Map.entry("baseball", "Baseball"),
        Map.entry("cricket", "Cricket"),
        Map.entry("mma", "MMA"),
        Map.entry("mixed martial arts", "MMA")
    );

    private final EventRepository eventRepository;
    private final CompetitionResolver competitionResolver;
    private final SeasonResolver seasonResolver;
    private final StageResolver stageResolver;
    private final TeamResolver teamResolver;
    private final VenueResolver venueResolver;
    private final ImportedEventStatusMapper statusMapper;
    private final CompetitionSportResolver competitionSportResolver;
    private final EventStatusPolicy eventStatusPolicy;

    public EventImportServiceImpl(
        EventRepository eventRepository,
        CompetitionResolver competitionResolver,
        SeasonResolver seasonResolver,
        StageResolver stageResolver,
        TeamResolver teamResolver,
        VenueResolver venueResolver,
        ImportedEventStatusMapper statusMapper,
        CompetitionSportResolver competitionSportResolver,
        EventStatusPolicy eventStatusPolicy
    ) {
        this.eventRepository = eventRepository;
        this.competitionResolver = competitionResolver;
        this.seasonResolver = seasonResolver;
        this.stageResolver = stageResolver;
        this.teamResolver = teamResolver;
        this.venueResolver = venueResolver;
        this.statusMapper = statusMapper;
        this.competitionSportResolver = competitionSportResolver;
        this.eventStatusPolicy = eventStatusPolicy;
    }

    @Override
    public ImportEventsResponse importEvents(ImportEventsRequest request) {
        if (request.data().isEmpty()) {
            return new ImportEventsResponse(0, 0, List.of(), List.of());
        }

        List<Long> importedIds = new ArrayList<>();
        List<ImportSkippedEventResponse> skippedEvents = new ArrayList<>();
        List<PreparedImportedEvent> preparedEvents = new ArrayList<>();

        for (int index = 0; index < request.data().size(); index++) {
            PreparationResult result = prepare(index + 1, request.data().get(index));
            if (result.isSkipped()) {
                skippedEvents.add(result.skippedEvent());
                continue;
            }
            preparedEvents.add(result.preparedEvent());
        }

        if (preparedEvents.isEmpty()) {
            return new ImportEventsResponse(0, skippedEvents.size(), List.of(), skippedEvents);
        }

        Map<CompetitionKey, CompetitionResolutionRequest> competitionRequests = new LinkedHashMap<>();
        Map<TeamKey, TeamResolutionRequest> teamRequests = new LinkedHashMap<>();
        Map<String, VenueResolutionRequest> venueRequests = new LinkedHashMap<>();

        for (PreparedImportedEvent preparedEvent : preparedEvents) {
            competitionRequests.putIfAbsent(preparedEvent.competitionKey(), preparedEvent.competitionRequest());

            if (preparedEvent.homeTeamRequest() != null) {
                teamRequests.putIfAbsent(preparedEvent.homeTeamKey(), preparedEvent.homeTeamRequest());
            }
            if (preparedEvent.awayTeamRequest() != null) {
                teamRequests.putIfAbsent(preparedEvent.awayTeamKey(), preparedEvent.awayTeamRequest());
            }
            if (preparedEvent.venueRequest() != null) {
                venueRequests.putIfAbsent(preparedEvent.venueKey(), preparedEvent.venueRequest());
            }
        }

        Map<CompetitionKey, com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition> competitions = new LinkedHashMap<>();
        competitionRequests.forEach((key, value) -> competitions.put(key, competitionResolver.resolve(value)));

        Map<SeasonKey, SeasonResolutionRequest> seasonRequests = new LinkedHashMap<>();
        for (PreparedImportedEvent preparedEvent : preparedEvents) {
            SeasonKey seasonKey = new SeasonKey(competitions.get(preparedEvent.competitionKey()).getId(), preparedEvent.payload().season());
            seasonRequests.putIfAbsent(seasonKey, new SeasonResolutionRequest(competitions.get(preparedEvent.competitionKey()), preparedEvent.payload().season()));
        }

        Map<SeasonKey, com.miloszpodsiadly.sportseventcalendar.domain.entity.Season> seasons = new LinkedHashMap<>();
        seasonRequests.forEach((key, value) -> seasons.put(key, seasonResolver.resolve(value)));

        Map<StageKey, StageResolutionRequest> stageRequests = new LinkedHashMap<>();
        for (PreparedImportedEvent preparedEvent : preparedEvents) {
            if (preparedEvent.stageTemplate() == null) {
                continue;
            }

            SeasonKey seasonKey = new SeasonKey(competitions.get(preparedEvent.competitionKey()).getId(), preparedEvent.payload().season());
            var season = seasons.get(seasonKey);
            StageResolutionRequest stageRequest = new StageResolutionRequest(
                season,
                preparedEvent.stageTemplate().name(),
                preparedEvent.stageTemplate().externalId(),
                preparedEvent.stageTemplate().ordering()
            );
            stageRequests.putIfAbsent(new StageKey(season.getId(), preparedEvent.stageTemplate().name(), preparedEvent.stageTemplate().externalId()), stageRequest);
        }

        Map<StageKey, Stage> stages = new LinkedHashMap<>();
        stageRequests.forEach((key, value) -> stages.put(key, stageResolver.resolve(value)));

        Map<TeamKey, Team> teams = new LinkedHashMap<>();
        teamRequests.forEach((key, value) -> teams.put(key, teamResolver.resolve(value)));

        Map<String, Venue> venues = new LinkedHashMap<>();
        venueRequests.forEach((key, value) -> venues.put(key, venueResolver.resolve(value)));

        Set<EventFingerprint> existingFingerprints = preloadFingerprints(preparedEvents);
        List<Event> eventsToSave = new ArrayList<>();

        for (PreparedImportedEvent preparedEvent : preparedEvents) {
            var competition = competitions.get(preparedEvent.competitionKey());
            SeasonKey seasonKey = new SeasonKey(competition.getId(), preparedEvent.payload().season());
            var season = seasons.get(seasonKey);
            var stage = preparedEvent.stageTemplate() == null
                ? null
                : stages.get(new StageKey(season.getId(), preparedEvent.stageTemplate().name(), preparedEvent.stageTemplate().externalId()));
            var homeTeam = preparedEvent.homeTeamKey() == null ? null : teams.get(preparedEvent.homeTeamKey());
            var awayTeam = preparedEvent.awayTeamKey() == null ? null : teams.get(preparedEvent.awayTeamKey());
            var venue = preparedEvent.venueKey() == null ? null : venues.get(preparedEvent.venueKey());

            EventFingerprint fingerprint = new EventFingerprint(
                competition.getId(),
                season.getId(),
                preparedEvent.startTimeUtc(),
                homeTeam != null ? homeTeam.getId() : null,
                awayTeam != null ? awayTeam.getId() : null
            );

            if (!existingFingerprints.add(fingerprint)) {
                skippedEvents.add(new ImportSkippedEventResponse(
                    preparedEvent.inputIndex(),
                    preparedEvent.payload().originCompetitionName(),
                    "Duplicate event in import batch or existing calendar range."
                ));
                continue;
            }

            eventsToSave.add(new Event(
                competition,
                season,
                stage,
                homeTeam,
                awayTeam,
                venue,
                eventStatusPolicy.resolve(preparedEvent.mappedStatus(), preparedEvent.startTimeUtc()),
                preparedEvent.startTimeUtc(),
                preparedEvent.payload().dateVenue(),
                preparedEvent.timeVenueUtc(),
                null,
                preparedEvent.payload().result() != null ? preparedEvent.payload().result().homeGoals() : null,
                preparedEvent.payload().result() != null ? preparedEvent.payload().result().awayGoals() : null
            ));
        }

        for (Event savedEvent : eventRepository.saveAll(eventsToSave)) {
            importedIds.add(savedEvent.getId());
        }

        return new ImportEventsResponse(importedIds.size(), skippedEvents.size(), importedIds, skippedEvents);
    }

    private PreparationResult prepare(int inputIndex, ImportedEventPayload payload) {
        try {
            LocalTime timeVenueUtc = LocalTime.parse(payload.timeVenueUTC());
            LocalDateTime startTimeUtc = LocalDateTime.of(payload.dateVenue(), timeVenueUtc);
            String sport = resolveSport(payload)
                .orElseThrow(() -> new IllegalArgumentException("Sport is required in import payload or must be inferable from competition metadata."));
            var mappedStatus = statusMapper.map(payload.status())
                .orElseThrow(() -> new IllegalArgumentException("Unsupported external status."));
            CompetitionResolutionRequest competitionRequest = new CompetitionResolutionRequest(
                payload.originCompetitionName(),
                sport,
                IMPORT_DEFAULT_COMPETITION_TYPE,
                IMPORT_DEFAULT_COMPETITION_SCOPE,
                payload.originCompetitionId()
            );
            TeamResolutionRequest homeTeamRequest = toTeamRequest(payload.homeTeam());
            TeamResolutionRequest awayTeamRequest = toTeamRequest(payload.awayTeam());
            VenueResolutionRequest venueRequest = payload.stadium() == null ? null : new VenueResolutionRequest(
                payload.stadium(),
                null,
                null,
                null
            );

            return PreparationResult.success(new PreparedImportedEvent(
                inputIndex,
                payload,
                timeVenueUtc,
                startTimeUtc,
                mappedStatus,
                new CompetitionKey(payload.originCompetitionName(), sport, payload.originCompetitionId()),
                competitionRequest,
                toStageTemplate(payload),
                toTeamKey(homeTeamRequest),
                homeTeamRequest,
                toTeamKey(awayTeamRequest),
                awayTeamRequest,
                payload.stadium(),
                venueRequest
            ));
        } catch (RuntimeException exception) {
            return PreparationResult.skipped(new ImportSkippedEventResponse(
                inputIndex,
                payload.originCompetitionName(),
                exception.getMessage()
            ));
        }
    }

    private Optional<String> resolveSport(ImportedEventPayload payload) {
        String explicitSport = trimToNull(payload.sport());
        if (explicitSport != null) {
            return Optional.of(canonicalizeSport(explicitSport));
        }
        return competitionSportResolver.resolveSport(payload);
    }

    private String canonicalizeSport(String value) {
        String normalized = value.trim().replaceAll("\\s+", " ").toLowerCase(Locale.ROOT);
        return SPORT_CANONICAL_NAMES.getOrDefault(normalized, toTitleCase(normalized));
    }

    private String toTitleCase(String value) {
        String[] words = value.split(" ");
        StringBuilder builder = new StringBuilder();
        for (String word : words) {
            if (word.isBlank()) {
                continue;
            }
            if (!builder.isEmpty()) {
                builder.append(' ');
            }
            builder.append(Character.toUpperCase(word.charAt(0)));
            if (word.length() > 1) {
                builder.append(word.substring(1));
            }
        }
        return builder.toString();
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }

    private Set<EventFingerprint> preloadFingerprints(List<PreparedImportedEvent> preparedEvents) {
        LocalDateTime minStart = preparedEvents.stream()
            .map(PreparedImportedEvent::startTimeUtc)
            .min(Comparator.naturalOrder())
            .orElseThrow();
        LocalDateTime maxStart = preparedEvents.stream()
            .map(PreparedImportedEvent::startTimeUtc)
            .max(Comparator.naturalOrder())
            .orElseThrow();

        return new HashSet<>(eventRepository.findCalendarEventsInRange(minStart.toLocalDate(), maxStart.toLocalDate()).stream()
            .map(event -> new EventFingerprint(
                event.getCompetition().getId(),
                event.getSeason().getId(),
                event.getStartTimeUtc(),
                event.getHomeTeam() != null ? event.getHomeTeam().getId() : null,
                event.getAwayTeam() != null ? event.getAwayTeam().getId() : null
            ))
            .toList());
    }

    private TeamResolutionRequest toTeamRequest(ImportedTeamPayload payload) {
        if (payload == null) {
            return null;
        }
        return new TeamResolutionRequest(
            payload.name(),
            payload.officialName(),
            payload.slug(),
            payload.abbreviation(),
            payload.teamCountryCode()
        );
    }

    private StageTemplate toStageTemplate(ImportedEventPayload payload) {
        if (payload.stage() == null) {
            return null;
        }
        return new StageTemplate(payload.stage().name(), payload.stage().id(), payload.stage().ordering());
    }

    private TeamKey toTeamKey(TeamResolutionRequest request) {
        if (request == null) {
            return null;
        }
        return new TeamKey(request.name(), request.slug());
    }

    private record PreparedImportedEvent(
        int inputIndex,
        ImportedEventPayload payload,
        LocalTime timeVenueUtc,
        LocalDateTime startTimeUtc,
        com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus mappedStatus,
        CompetitionKey competitionKey,
        CompetitionResolutionRequest competitionRequest,
        StageTemplate stageTemplate,
        TeamKey homeTeamKey,
        TeamResolutionRequest homeTeamRequest,
        TeamKey awayTeamKey,
        TeamResolutionRequest awayTeamRequest,
        String venueKey,
        VenueResolutionRequest venueRequest
    ) {
    }

    private record PreparationResult(
        PreparedImportedEvent preparedEvent,
        ImportSkippedEventResponse skippedEvent
    ) {
        private static PreparationResult success(PreparedImportedEvent preparedEvent) {
            return new PreparationResult(preparedEvent, null);
        }

        private static PreparationResult skipped(ImportSkippedEventResponse skippedEvent) {
            return new PreparationResult(null, skippedEvent);
        }

        private boolean isSkipped() {
            return skippedEvent != null;
        }
    }

    private record CompetitionKey(String name, String sport, String originCompetitionId) {
    }

    private record SeasonKey(Long competitionId, Integer seasonYear) {
    }

    private record StageKey(Long seasonId, String name, String externalId) {
    }

    private record StageTemplate(String name, String externalId, Integer ordering) {
    }

    private record TeamKey(String name, String slug) {
    }

    private record EventFingerprint(Long competitionId, Long seasonId, LocalDateTime startTimeUtc, Long homeTeamId, Long awayTeamId) {
    }
}
