package com.miloszpodsiadly.sportseventcalendar.service.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.dto.request.CreateEventRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventDetailResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventSummaryResponse;
import com.miloszpodsiadly.sportseventcalendar.exception.ResourceNotFoundException;
import com.miloszpodsiadly.sportseventcalendar.mapper.EventMapper;
import com.miloszpodsiadly.sportseventcalendar.repository.EventRepository;
import com.miloszpodsiadly.sportseventcalendar.service.EventService;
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

import java.util.List;

@Service
@Transactional(readOnly = true)
public class EventServiceImpl implements EventService {

    private final EventRepository eventRepository;
    private final CompetitionResolver competitionResolver;
    private final SeasonResolver seasonResolver;
    private final StageResolver stageResolver;
    private final TeamResolver teamResolver;
    private final VenueResolver venueResolver;
    private final EventStatusPolicy eventStatusPolicy;
    private final EventMapper eventMapper;

    public EventServiceImpl(
        EventRepository eventRepository,
        CompetitionResolver competitionResolver,
        SeasonResolver seasonResolver,
        StageResolver stageResolver,
        TeamResolver teamResolver,
        VenueResolver venueResolver,
        EventStatusPolicy eventStatusPolicy,
        EventMapper eventMapper
    ) {
        this.eventRepository = eventRepository;
        this.competitionResolver = competitionResolver;
        this.seasonResolver = seasonResolver;
        this.stageResolver = stageResolver;
        this.teamResolver = teamResolver;
        this.venueResolver = venueResolver;
        this.eventStatusPolicy = eventStatusPolicy;
        this.eventMapper = eventMapper;
    }

    @Override
    @Transactional
    public List<EventSummaryResponse> getEvents() {
        return eventRepository.findAll()
            .stream()
            .peek(this::refreshStatus)
            .map(eventMapper::toSummary)
            .toList();
    }

    @Override
    @Transactional
    public EventDetailResponse getEvent(Long id) {
        Event event = eventRepository.findById(id)
            .orElseThrow(() -> new ResourceNotFoundException("Event " + id + " was not found"));

        refreshStatus(event);
        return eventMapper.toDetail(event);
    }

    @Override
    @Transactional
    public EventDetailResponse createEvent(CreateEventRequest request) {
        validateTeams(request);

        var competition = competitionResolver.resolve(new CompetitionResolutionRequest(
            request.competitionName(),
            request.sport(),
            request.competitionType(),
            request.scope(),
            request.originCompetitionId()
        ));
        var season = seasonResolver.resolve(new SeasonResolutionRequest(competition, request.season()));
        var stage = stageResolver.resolve(new StageResolutionRequest(season, request.stageName(), null, null));

        Event event = new Event(
            competition,
            season,
            stage,
            teamResolver.resolve(new TeamResolutionRequest(
                request.homeTeamName(),
                null,
                null,
                request.homeTeamShortName(),
                request.homeTeamCountryCode()
            )),
            teamResolver.resolve(new TeamResolutionRequest(
                request.awayTeamName(),
                null,
                null,
                request.awayTeamShortName(),
                request.awayTeamCountryCode()
            )),
            venueResolver.resolve(new VenueResolutionRequest(
                request.venueName(),
                request.venueCity(),
                request.venueCountryCode(),
                request.venueTimezone()
            )),
            eventStatusPolicy.resolve(request.status(), request.startTimeUtc()),
            request.startTimeUtc(),
            request.dateVenue(),
            request.startTimeUtc().toLocalTime(),
            request.timeVenueLocal(),
            request.homeScore(),
            request.awayScore()
        );

        Event savedEvent = eventRepository.save(event);
        return eventMapper.toDetail(savedEvent);
    }

    private void validateTeams(CreateEventRequest request) {
        if (request.homeTeamName().equalsIgnoreCase(request.awayTeamName())) {
            throw new IllegalArgumentException("Home team and away team must be different");
        }
    }

    private void refreshStatus(Event event) {
        event.updateStatus(eventStatusPolicy.resolve(event.getStatus(), event.getStartTimeUtc()));
    }
}
