package com.miloszpodsiadly.sportseventcalendar.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.SerializationFeature;
import com.fasterxml.jackson.datatype.jsr310.JavaTimeModule;
import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportEventsRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.request.CreateEventRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventDetailResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventSummaryResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.EventTeamResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.ImportEventsResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.VenueResponse;
import com.miloszpodsiadly.sportseventcalendar.exception.GlobalExceptionHandler;
import com.miloszpodsiadly.sportseventcalendar.service.EventImportService;
import com.miloszpodsiadly.sportseventcalendar.service.EventService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.MediaType;
import org.springframework.http.converter.json.MappingJackson2HttpMessageConverter;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.validation.beanvalidation.LocalValidatorFactoryBean;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.List;

import static com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus.SCHEDULED;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class EventControllerTest {

    private final EventService eventService = mock(EventService.class);
    private final EventImportService eventImportService = mock(EventImportService.class);
    private final ObjectMapper objectMapper = new ObjectMapper()
        .registerModule(new JavaTimeModule())
        .disable(SerializationFeature.WRITE_DATES_AS_TIMESTAMPS);
    private MockMvc mockMvc;

    @BeforeEach
    void setUp() {
        LocalValidatorFactoryBean validator = new LocalValidatorFactoryBean();
        validator.afterPropertiesSet();

        mockMvc = MockMvcBuilders.standaloneSetup(new EventController(eventService, eventImportService))
            .setControllerAdvice(new GlobalExceptionHandler())
            .setValidator(validator)
            .setMessageConverters(new MappingJackson2HttpMessageConverter(objectMapper))
            .build();
    }

    @Test
    void shouldReturnEvents() throws Exception {
        when(eventService.getEvents()).thenReturn(List.of(sampleSummary()));

        mockMvc.perform(get("/api/events").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].competitionName").value("Austrian Bundesliga"))
            .andExpect(jsonPath("$[0].homeTeam.name").value("Red Bull Salzburg"));
    }

    @Test
    void shouldReturnOneEvent() throws Exception {
        when(eventService.getEvent(1L)).thenReturn(sampleDetail());

        mockMvc.perform(get("/api/events/1").accept(MediaType.APPLICATION_JSON))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.venue.name").value("Red Bull Arena"));
    }

    @Test
    void shouldCreateEvent() throws Exception {
        when(eventService.createEvent(any(CreateEventRequest.class))).thenReturn(sampleDetail());

        mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(sampleCreateRequest())))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.competitionName").value("Austrian Bundesliga"))
            .andExpect(jsonPath("$.status").value("SCHEDULED"));
    }

    @Test
    void shouldImportEvents() throws Exception {
        when(eventImportService.importEvents(any(ImportEventsRequest.class)))
            .thenReturn(new ImportEventsResponse(1, 0, List.of(10L), List.of()));

        mockMvc.perform(post("/api/events/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content("{\"data\":[]}"))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.importedCount").value(1));
    }

    @Test
    void shouldAcceptImportPayloadWithExplicitSport() throws Exception {
        when(eventImportService.importEvents(any(ImportEventsRequest.class)))
            .thenReturn(new ImportEventsResponse(1, 0, List.of(20L), List.of()));

        mockMvc.perform(post("/api/events/import")
                .contentType(MediaType.APPLICATION_JSON)
                .content("""
                    {
                      "data": [
                        {
                          "season": 2026,
                          "status": "Scheduled",
                          "timeVenueUTC": "19:00:00",
                          "dateVenue": "2026-04-10",
                          "sport": "Football",
                          "originCompetitionId": "custom:league",
                          "originCompetitionName": "Completely Custom League Name"
                        }
                      ]
                    }
                    """))
            .andExpect(status().isCreated())
            .andExpect(jsonPath("$.importedCount").value(1))
            .andExpect(jsonPath("$.importedEventIds[0]").value(20));
    }

    @Test
    void shouldRejectInvalidCreateRequest() throws Exception {
        CreateEventRequest invalidRequest = new CreateEventRequest(
            "",
            "Football",
            "LEAGUE",
            "INTERNATIONAL",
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
            null,
            LocalDate.of(2026, 7, 18),
            LocalTime.of(18, 30),
            null,
            null,
            "ABL-01"
        );

        mockMvc.perform(post("/api/events")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidRequest)))
            .andExpect(status().isBadRequest())
            .andExpect(jsonPath("$.message").value("Validation failed"))
            .andExpect(jsonPath("$.details[0]").exists());
    }

    private EventSummaryResponse sampleSummary() {
        return new EventSummaryResponse(
            1L,
            "Austrian Bundesliga",
            "Football",
            "AUT",
            1,
            "Regular Season",
            2026,
            SCHEDULED,
            LocalDateTime.of(2026, 7, 18, 16, 30),
            LocalDate.of(2026, 7, 18),
            LocalTime.of(16, 30),
            LocalTime.of(18, 30),
            new EventTeamResponse("Red Bull Salzburg", "Red Bull Salzburg", "red-bull-salzburg", "RBS", "AUT"),
            new EventTeamResponse("SK Sturm Graz", "SK Sturm Graz", "sk-sturm-graz", "STU", "AUT"),
            new VenueResponse("Red Bull Arena", "Salzburg", "AUT", "Europe/Vienna"),
            null,
            null
        );
    }

    private EventDetailResponse sampleDetail() {
        return new EventDetailResponse(
            1L,
            "Austrian Bundesliga",
            "Football",
            "AUT",
            1,
            "Regular Season",
            2026,
            SCHEDULED,
            LocalDateTime.of(2026, 7, 18, 16, 30),
            LocalDate.of(2026, 7, 18),
            LocalTime.of(16, 30),
            LocalTime.of(18, 30),
            new EventTeamResponse("Red Bull Salzburg", "Red Bull Salzburg", "red-bull-salzburg", "RBS", "AUT"),
            new EventTeamResponse("SK Sturm Graz", "SK Sturm Graz", "sk-sturm-graz", "STU", "AUT"),
            new VenueResponse("Red Bull Arena", "Salzburg", "AUT", "Europe/Vienna"),
            null,
            null,
            "ABL-01",
            LocalDateTime.of(2026, 3, 18, 12, 0),
            LocalDateTime.of(2026, 3, 18, 12, 0)
        );
    }

    private CreateEventRequest sampleCreateRequest() {
        return new CreateEventRequest(
            "Austrian Bundesliga",
            "Football",
            "LEAGUE",
            "INTERNATIONAL",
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
            null,
            null,
            "ABL-01"
        );
    }
}
