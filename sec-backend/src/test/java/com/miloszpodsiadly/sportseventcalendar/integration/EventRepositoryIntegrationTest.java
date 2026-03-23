package com.miloszpodsiadly.sportseventcalendar.integration;

import com.miloszpodsiadly.sportseventcalendar.JpaIntegrationTestConfig;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Event;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Sport;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Stage;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import com.miloszpodsiadly.sportseventcalendar.repository.CompetitionRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.EventRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.SeasonRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.SportRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.StageRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.TeamRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.VenueRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
    classes = JpaIntegrationTestConfig.class,
    properties = {
        "spring.datasource.url=jdbc:h2:mem:eventrepository;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration"
    }
)
@Transactional
class EventRepositoryIntegrationTest {

    @Autowired
    private EventRepository eventRepository;

    @Autowired
    private SportRepository sportRepository;

    @Autowired
    private CompetitionRepository competitionRepository;

    @Autowired
    private SeasonRepository seasonRepository;

    @Autowired
    private StageRepository stageRepository;

    @Autowired
    private TeamRepository teamRepository;

    @Autowired
    private VenueRepository venueRepository;

    @Test
    void shouldReturnCalendarEventsOrderedByDateAndKickoff() {
        Sport sport = sportRepository.save(new Sport("football", "Football"));
        Competition competition = competitionRepository.save(new Competition(
            "football:premier-league",
            "Premier League",
            sport,
            "LEAGUE",
            "DOMESTIC",
            "EPL-01"
        ));
        Season season = seasonRepository.save(new Season(competition, "2026/2027", 2026, 2027, false));
        Stage stage = stageRepository.save(new Stage(season, "Matchday 1", "MD1", 1));
        Team homeOne = teamRepository.save(new Team("Arsenal", "Arsenal FC", "arsenal", "ARS", "ENG"));
        Team awayOne = teamRepository.save(new Team("Chelsea", "Chelsea FC", "chelsea", "CHE", "ENG"));
        Team homeTwo = teamRepository.save(new Team("Liverpool", "Liverpool FC", "liverpool", "LIV", "ENG"));
        Team awayTwo = teamRepository.save(new Team("Everton", "Everton FC", "everton", "EVE", "ENG"));
        Venue venue = venueRepository.save(new Venue("Emirates Stadium", "London", "ENG", "Europe/London"));

        Event laterEvent = eventRepository.save(new Event(
            competition,
            season,
            stage,
            homeTwo,
            awayTwo,
            venue,
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 9, 12, 15, 0),
            LocalDate.of(2026, 9, 12),
            LocalTime.of(15, 0),
            LocalTime.of(16, 0),
            null,
            null
        ));
        Event earlierEvent = eventRepository.save(new Event(
            competition,
            season,
            stage,
            homeOne,
            awayOne,
            venue,
            EventStatus.SCHEDULED,
            LocalDateTime.of(2026, 9, 11, 11, 30),
            LocalDate.of(2026, 9, 11),
            LocalTime.of(11, 30),
            LocalTime.of(12, 30),
            null,
            null
        ));

        var events = eventRepository.findCalendarEventsInRange(LocalDate.of(2026, 9, 11), LocalDate.of(2026, 9, 12));

        assertThat(events).hasSize(2);
        assertThat(events.get(0).getId()).isEqualTo(earlierEvent.getId());
        assertThat(events.get(1).getId()).isEqualTo(laterEvent.getId());
        assertThat(events.get(0).getCompetition().getName()).isEqualTo("Premier League");
        assertThat(events.get(0).getStage().getName()).isEqualTo("Matchday 1");
        assertThat(events.get(0).getVenue().getName()).isEqualTo("Emirates Stadium");
    }
}
