package com.miloszpodsiadly.sportseventcalendar.service.importing.impl;

import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedEventPayload;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

class KeywordCompetitionSportResolverTest {

    private final KeywordCompetitionSportResolver resolver = new KeywordCompetitionSportResolver();

    @Test
    void shouldInferFootballFromCompetitionName() {
        assertThat(resolver.resolveSport(payload("UCL", "UEFA Champions League"))).contains("Football");
        assertThat(resolver.resolveSport(payload("PL1-01", "1 Liga"))).contains("Football");
        assertThat(resolver.resolveSport(payload("EPL", "Premier League"))).contains("Football");
    }

    @Test
    void shouldInferIceHockeyFromCompetitionName() {
        assertThat(resolver.resolveSport(payload("ihl", "International Hockey League"))).contains("Ice Hockey");
        assertThat(resolver.resolveSport(payload("nhl", "NHL"))).contains("Ice Hockey");
    }

    @Test
    void shouldInferBasketballFromCompetitionName() {
        assertThat(resolver.resolveSport(payload("NBA", "NBA Finals"))).contains("Basketball");
        assertThat(resolver.resolveSport(payload("EL", "EuroLeague"))).contains("Basketball");
    }

    @Test
    void shouldInferSportFromCompetitionIdWhenNameIsMissingInternally() {
        ImportedEventPayload payload = new ImportedEventPayload(
            2026,
            "scheduled",
            "12:00:00",
            LocalDate.of(2026, 1, 1),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            "UCL",
            " "
        );

        assertThat(resolver.resolveSport(payload)).contains("Football");
    }

    @Test
    void shouldInferHandballBeforeGenericFootballKeywords() {
        assertThat(resolver.resolveSport(payload("EHCL", "EHF Champions League"))).contains("Handball");
        assertThat(resolver.resolveSport(payload("HBL", "Handball Bundesliga"))).contains("Handball");
    }

    @Test
    void shouldInferAdditionalConfiguredSports() {
        assertThat(resolver.resolveSport(payload("VNL", "Volleyball Nations League"))).contains("Volleyball");
        assertThat(resolver.resolveSport(payload("URC", "United Rugby Championship"))).contains("Rugby Union");
        assertThat(resolver.resolveSport(payload("IPL", "Indian Premier League Cricket"))).contains("Cricket");
        assertThat(resolver.resolveSport(payload("UFC", "UFC Fight Night"))).contains("MMA");
        assertThat(resolver.resolveSport(payload("ATP", "ATP Finals"))).contains("Tennis");
        assertThat(resolver.resolveSport(payload("MLB", "MLB World Series"))).contains("Baseball");
    }

    @Test
    void shouldReturnEmptyWhenSportCannotBeInferred() {
        assertThat(resolver.resolveSport(payload("unknown", "Continental Super Cup"))).isEqualTo(Optional.empty());
    }

    private ImportedEventPayload payload(String originCompetitionId, String originCompetitionName) {
        return new ImportedEventPayload(
            2026,
            "scheduled",
            "12:00:00",
            LocalDate.of(2026, 1, 1),
            null,
            null,
            null,
            null,
            null,
            null,
            null,
            originCompetitionId,
            originCompetitionName
        );
    }
}
