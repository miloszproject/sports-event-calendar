package com.miloszpodsiadly.sportseventcalendar.service.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarDayResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarDaySummaryResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarMonthResponse;
import com.miloszpodsiadly.sportseventcalendar.mapper.EventMapper;
import com.miloszpodsiadly.sportseventcalendar.repository.EventRepository;
import com.miloszpodsiadly.sportseventcalendar.service.CalendarService;
import com.miloszpodsiadly.sportseventcalendar.service.policy.EventStatusPolicy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.YearMonth;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@Transactional(readOnly = true)
public class CalendarServiceImpl implements CalendarService {

    private final EventRepository eventRepository;
    private final EventStatusPolicy eventStatusPolicy;
    private final EventMapper eventMapper;

    public CalendarServiceImpl(EventRepository eventRepository, EventStatusPolicy eventStatusPolicy, EventMapper eventMapper) {
        this.eventRepository = eventRepository;
        this.eventStatusPolicy = eventStatusPolicy;
        this.eventMapper = eventMapper;
    }

    @Override
    @Transactional
    public CalendarMonthResponse getMonth(int year, int month, String sport, String competition, Integer season) {
        YearMonth yearMonth = YearMonth.of(year, month);
        List<Event> events = loadEvents(yearMonth.atDay(1), yearMonth.atEndOfMonth(), sport, competition, season);

        Map<LocalDate, List<Event>> byDate = events.stream()
            .collect(Collectors.groupingBy(Event::getDateVenue));

        List<CalendarDaySummaryResponse> days = byDate.entrySet().stream()
            .sorted(Map.Entry.comparingByKey())
            .map(entry -> new CalendarDaySummaryResponse(
                entry.getKey(),
                entry.getValue().size(),
                entry.getValue().stream()
                    .sorted(byKickoff())
                    .limit(2)
                    .map(eventMapper::toCalendarPreview)
                    .toList()
            ))
            .toList();

        return new CalendarMonthResponse(year, month, days);
    }

    @Override
    @Transactional
    public CalendarDayResponse getDay(LocalDate date, String sport, String competition, Integer season) {
        List<Event> events = loadEvents(date, date, sport, competition, season);

        List<Event> sortedEvents = events.stream()
            .sorted(byKickoff())
            .toList();

        return new CalendarDayResponse(
            date,
            sortedEvents.size(),
            sortedEvents.stream().map(eventMapper::toSummary).toList()
        );
    }

    private List<Event> loadEvents(LocalDate dateFrom, LocalDate dateTo, String sport, String competition, Integer season) {
        String normalizedSport = normalizeFilter(sport);
        String normalizedCompetition = normalizeFilter(competition);

        return eventRepository.findCalendarEventsInRange(dateFrom, dateTo)
            .stream()
            .peek(this::refreshStatus)
            .filter(event -> matchesSport(event, normalizedSport))
            .filter(event -> matchesCompetition(event, normalizedCompetition))
            .filter(event -> matchesSeason(event, season))
            .toList();
    }

    private void refreshStatus(Event event) {
        event.updateStatus(eventStatusPolicy.resolve(event.getStatus(), event.getStartTimeUtc()));
    }

    private Comparator<Event> byKickoff() {
        return Comparator
            .comparing((Event event) -> event.getTimeVenueLocal() != null ? event.getTimeVenueLocal() : event.getTimeVenueUtc(), Comparator.nullsLast(LocalTime::compareTo))
            .thenComparing(Event::getStartTimeUtc);
    }

    private boolean matchesSport(Event event, String sport) {
        if (sport == null) {
            return true;
        }
        return event.getCompetition() != null
            && event.getCompetition().getSport() != null
            && sport.equals(normalizeFilter(event.getCompetition().getSport().getName()));
    }

    private boolean matchesCompetition(Event event, String competition) {
        if (competition == null) {
            return true;
        }
        return event.getCompetition() != null
            && competition.equals(normalizeFilter(event.getCompetition().getName()));
    }

    private boolean matchesSeason(Event event, Integer season) {
        if (season == null) {
            return true;
        }
        return event.getSeason() != null && season.equals(event.getSeason().getYearStart());
    }

    private String normalizeFilter(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed.toLowerCase(Locale.ROOT);
    }
}
