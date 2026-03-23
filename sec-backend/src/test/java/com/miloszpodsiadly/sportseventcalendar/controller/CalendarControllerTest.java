package com.miloszpodsiadly.sportseventcalendar.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarDayResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarDaySummaryResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarEventPreviewResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarMonthResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventSummaryResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventTeamResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.VenueResponse;
import com.miloszpodsiadly.sportseventcalendar.service.CalendarService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class CalendarControllerTest {

    private final CalendarService calendarService = mock(CalendarService.class);
    private final ObjectMapper objectMapper = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        mockMvc = MockMvcBuilders.standaloneSetup(new CalendarController(calendarService))
            .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
            .build();
    }

    @Test
    void shouldReturnMonthSummary() throws Exception {
        when(calendarService.getMonth(2026, 9, null, null, null))
            .thenReturn(new CalendarMonthResponse(
                2026,
                9,
                List.of(new CalendarDaySummaryResponse(
                    LocalDate.of(2026, 9, 12),
                    10,
                    List.of(new CalendarEventPreviewResponse(85L, "Premier League", "Matchday 3", EventStatus.SCHEDULED, LocalTime.of(13, 30), "ARS", "CHE"))
                ))
            ));

        mockMvc.perform(get("/api/calendar/month?year=2026&month=9").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.year").value(2026))
            .andExpect(jsonPath("$.days[0].eventCount").value(10))
            .andExpect(jsonPath("$.days[0].previews[0].competitionName").value("Premier League"));
    }

    @Test
    void shouldReturnDayDetails() throws Exception {
        when(calendarService.getDay(LocalDate.of(2026, 9, 12), null, null, null))
            .thenReturn(new CalendarDayResponse(
                LocalDate.of(2026, 9, 12),
                2,
                List.of(sampleSummary())
            ));

        mockMvc.perform(get("/api/calendar/day?date=2026-09-12").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.totalEvents").value(2))
            .andExpect(jsonPath("$.events[0].competitionName").value("Premier League"));
    }

    private EventSummaryResponse sampleSummary() {
        return new EventSummaryResponse(
            85L,
            "Premier League",
            "Football",
            "ENG",
            1,
            "Matchday 3",
            2026,
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 9, 12, 12, 30),
            LocalDate.of(2026, 9, 12),
            LocalTime.of(12, 30),
            LocalTime.of(13, 30),
            new EventTeamResponse("Arsenal", "Arsenal FC", "arsenal", "ARS", "ENG"),
            new EventTeamResponse("Chelsea", "Chelsea FC", "chelsea", "CHE", "ENG"),
            new VenueResponse("Emirates Stadium", "London", "ENG", "Europe/London"),
            null,
            null
        );
    }
}
