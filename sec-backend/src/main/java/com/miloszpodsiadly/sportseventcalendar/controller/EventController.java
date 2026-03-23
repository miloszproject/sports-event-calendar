package com.miloszpodsiadly.sportseventcalendar.controller;

import com.miloszpodsiadly.sportseventcalendar.dto.request.CreateEventRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportEventsRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventDetailResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.ImportEventsResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventSummaryResponse;
import com.miloszpodsiadly.sportseventcalendar.service.EventImportService;
import com.miloszpodsiadly.sportseventcalendar.service.EventService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/events")
public class EventController {

    private final EventService eventService;
    private final EventImportService eventImportService;

    public EventController(EventService eventService, EventImportService eventImportService) {
        this.eventService = eventService;
        this.eventImportService = eventImportService;
    }

    @GetMapping
    public List<EventSummaryResponse> getEvents() {
        return eventService.getEvents();
    }

    @GetMapping("/{id}")
    public EventDetailResponse getEvent(@PathVariable Long id) {
        return eventService.getEvent(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public EventDetailResponse createEvent(@Valid @RequestBody CreateEventRequest request) {
        return eventService.createEvent(request);
    }

    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    public ImportEventsResponse importEvents(@Valid @RequestBody ImportEventsRequest request) {
        return eventImportService.importEvents(request);
    }
}
