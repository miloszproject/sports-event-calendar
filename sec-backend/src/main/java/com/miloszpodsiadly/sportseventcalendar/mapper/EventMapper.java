package com.miloszpodsiadly.sportseventcalendar.mapper;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarEventPreviewResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventDetailResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventSummaryResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventTeamResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.VenueResponse;
import org.springframework.stereotype.Component;

@Component
public class EventMapper {

    public EventSummaryResponse toSummary(Event event) {
        return new EventSummaryResponse(
            event.getId(),
            event.getCompetition().getName(),
            event.getCompetition().getSport().getName(),
            event.getCompetition().getCountryCode(),
            event.getCompetition().getLevel(),
            event.getStage() != null ? event.getStage().getName() : null,
            event.getSeason().getYearStart(),
            event.getStatus(),
            event.getStartTimeUtc(),
            event.getDateVenue(),
            event.getTimeVenueUtc(),
            event.getTimeVenueLocal(),
            toTeam(event.getHomeTeam()),
            toTeam(event.getAwayTeam()),
            toVenue(event.getVenue()),
            event.getHomeScore(),
            event.getAwayScore()
        );
    }

    public EventDetailResponse toDetail(Event event) {
        return new EventDetailResponse(
            event.getId(),
            event.getCompetition().getName(),
            event.getCompetition().getSport().getName(),
            event.getCompetition().getCountryCode(),
            event.getCompetition().getLevel(),
            event.getStage() != null ? event.getStage().getName() : null,
            event.getSeason().getYearStart(),
            event.getStatus(),
            event.getStartTimeUtc(),
            event.getDateVenue(),
            event.getTimeVenueUtc(),
            event.getTimeVenueLocal(),
            toTeam(event.getHomeTeam()),
            toTeam(event.getAwayTeam()),
            toVenue(event.getVenue()),
            event.getHomeScore(),
            event.getAwayScore(),
            event.getCompetition().getOriginCompetitionId(),
            event.getCreatedAt(),
            event.getUpdatedAt()
        );
    }

    public CalendarEventPreviewResponse toCalendarPreview(Event event) {
        return new CalendarEventPreviewResponse(
            event.getId(),
            event.getCompetition().getName(),
            event.getStage() != null ? event.getStage().getName() : null,
            event.getStatus(),
            event.getTimeVenueLocal() != null ? event.getTimeVenueLocal() : event.getTimeVenueUtc(),
            event.getHomeTeam() != null ? event.getHomeTeam().getShortName() != null ? event.getHomeTeam().getShortName() : event.getHomeTeam().getName() : "TBD",
            event.getAwayTeam() != null ? event.getAwayTeam().getShortName() != null ? event.getAwayTeam().getShortName() : event.getAwayTeam().getName() : "TBD"
        );
    }

    private EventTeamResponse toTeam(Team team) {
        if (team == null) {
            return null;
        }
        return new EventTeamResponse(
            team.getName(),
            team.getOfficialName(),
            team.getSlug(),
            team.getShortName(),
            team.getCountryCode()
        );
    }

    private VenueResponse toVenue(Venue venue) {
        if (venue == null) {
            return null;
        }
        return new VenueResponse(venue.getName(), venue.getCity(), venue.getCountryCode(), venue.getTimezone());
    }
}
