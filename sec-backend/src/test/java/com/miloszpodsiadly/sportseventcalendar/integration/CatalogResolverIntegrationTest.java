package com.miloszpodsiadly.sportseventcalendar.integration;

import com.miloszpodsiadly.sportseventcalendar.JpaIntegrationTestConfig;
import com.miloszpodsiadly.sportseventcalendar.repository.CompetitionRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.SeasonRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.SportRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.StageRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.TeamRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.VenueRepository;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.CompetitionResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.SeasonResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.StageResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.TeamResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.VenueResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.CompetitionResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.SeasonResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.StageResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.TeamResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.VenueResolutionRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(
    classes = JpaIntegrationTestConfig.class,
    properties = {
        "spring.datasource.url=jdbc:h2:mem:catalogresolver;MODE=PostgreSQL;DB_CLOSE_DELAY=-1",
        "spring.datasource.driver-class-name=org.h2.Driver",
        "spring.datasource.username=sa",
        "spring.datasource.password=",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "spring.flyway.enabled=false",
        "spring.autoconfigure.exclude=org.springframework.boot.autoconfigure.flyway.FlywayAutoConfiguration"
    }
)
@Transactional
class CatalogResolverIntegrationTest {

    @Autowired
    private CompetitionResolver competitionResolver;

    @Autowired
    private SeasonResolver seasonResolver;

    @Autowired
    private StageResolver stageResolver;

    @Autowired
    private TeamResolver teamResolver;

    @Autowired
    private VenueResolver venueResolver;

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
    void shouldPersistAndReuseResolvedCatalogEntities() {
        var competitionRequest = new CompetitionResolutionRequest(
            "UEFA Europa League",
            "Football",
            "TOURNAMENT",
            "INTERNATIONAL",
            "UEL-01"
        );

        var competition = competitionResolver.resolve(competitionRequest);
        var reusedCompetition = competitionResolver.resolve(competitionRequest);
        var season = seasonResolver.resolve(new SeasonResolutionRequest(competition, 2026));
        var reusedSeason = seasonResolver.resolve(new SeasonResolutionRequest(competition, 2026));
        var stage = stageResolver.resolve(new StageResolutionRequest(season, "League Phase", "LEAGUE_PHASE", 1));
        var reusedStage = stageResolver.resolve(new StageResolutionRequest(season, "League Phase", "LEAGUE_PHASE", 1));
        var team = teamResolver.resolve(new TeamResolutionRequest("Legia Warszawa", "Legia Warszawa", "legia-warszawa", "LEG", "pol"));
        var reusedTeam = teamResolver.resolve(new TeamResolutionRequest("Legia Warszawa", "Legia Warszawa", "legia-warszawa", "LEG", "pol"));
        var venue = venueResolver.resolve(new VenueResolutionRequest("National Stadium", "Warsaw", "pol", "Europe/Warsaw"));
        var reusedVenue = venueResolver.resolve(new VenueResolutionRequest("National Stadium", "Warsaw", "pol", "Europe/Warsaw"));

        assertThat(reusedCompetition.getId()).isEqualTo(competition.getId());
        assertThat(reusedSeason.getId()).isEqualTo(season.getId());
        assertThat(reusedStage.getId()).isEqualTo(stage.getId());
        assertThat(reusedTeam.getId()).isEqualTo(team.getId());
        assertThat(reusedVenue.getId()).isEqualTo(venue.getId());

        assertThat(team.getCountryCode()).isEqualTo("POL");
        assertThat(venue.getCountryCode()).isEqualTo("POL");

        assertThat(sportRepository.count()).isEqualTo(1);
        assertThat(competitionRepository.count()).isEqualTo(1);
        assertThat(seasonRepository.count()).isEqualTo(1);
        assertThat(stageRepository.count()).isEqualTo(1);
        assertThat(teamRepository.count()).isEqualTo(1);
        assertThat(venueRepository.count()).isEqualTo(1);
    }
}
