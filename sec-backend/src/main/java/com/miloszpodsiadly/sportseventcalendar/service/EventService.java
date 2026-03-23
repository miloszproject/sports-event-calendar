package com.miloszpodsiadly.sportseventcalendar.service;

import com.miloszpodsiadly.sportseventcalendar.dto.request.CreateEventRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventDetailResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventSummaryResponse;

import java.util.List;

public interface EventService {

    List<EventSummaryResponse> getEvents();

    EventDetailResponse getEvent(Long id);

    EventDetailResponse createEvent(CreateEventRequest request);
}
