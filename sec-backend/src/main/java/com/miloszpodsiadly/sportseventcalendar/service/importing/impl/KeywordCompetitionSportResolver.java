package com.miloszpodsiadly.sportseventcalendar.service.importing.impl;

import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportedEventPayload;
import com.miloszpodsiadly.sportseventcalendar.service.importing.CompetitionSportResolver;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Optional;

@Component
public class KeywordCompetitionSportResolver implements CompetitionSportResolver {

    private static final List<SportRule> SPORT_RULES = List.of(
        new SportRule("Ice Hockey", List.of("nhl", "ihl"), List.of("ice hockey", "hockey", "nhl")),
        new SportRule("Basketball", List.of("nba", "el", "acb"), List.of("basketball", "nba", "euroleague", "liga acb")),
        new SportRule("Handball", List.of("ehcl", "hbl"), List.of("handball", "ehf", "handbol")),
        new SportRule("Volleyball", List.of("vnl", "vpl"), List.of("volleyball", "plusliga", "nations league")),
        new SportRule("Tennis", List.of("atp", "wta", "itf"), List.of("tennis", "atp", "wta", "grand slam", "challenger")),
        new SportRule("Rugby Union", List.of("urc", "6n", "sixn"), List.of("rugby", "six nations", "united rugby championship")),
        new SportRule("Baseball", List.of("mlb"), List.of("baseball", "mlb")),
        new SportRule("Cricket", List.of("ipl", "icc"), List.of("cricket", "ipl", "test championship")),
        new SportRule("MMA", List.of("ufc", "ksw", "pfl", "bellator"), List.of("mma", "ufc", "bellator", "professional fighters league", "ksw")),
        new SportRule("Football", List.of("ucl", "uel", "uecl", "epl", "pl1", "pl2", "pl3", "abl"), List.of("football", "soccer", "uefa", "premier league", "champions league", "europa league", "conference league", "ekstraklasa", "la liga", "bundesliga", "serie a", "ligue 1", "eredivisie", "1 liga", "2 liga", "3 liga"
            )
        )
    );

    @Override
    public Optional<String> resolveSport(ImportedEventPayload payload) {
        if ((payload.originCompetitionName() == null || payload.originCompetitionName().isBlank())
            && (payload.originCompetitionId() == null || payload.originCompetitionId().isBlank())) {
            return Optional.empty();
        }

        String normalizedCompetitionName = normalize(payload.originCompetitionName());
        String normalizedCompetitionId = normalize(payload.originCompetitionId());

        return SPORT_RULES.stream()
            .filter(rule -> rule.matches(normalizedCompetitionId, normalizedCompetitionName))
            .map(SportRule::sport)
            .findFirst();
    }

    private String normalize(String value) {
        if (value == null) {
            return "";
        }
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ");
    }

    private record SportRule(String sport, List<String> idHints, List<String> nameHints) {

        private boolean matches(String normalizedCompetitionId, String normalizedCompetitionName) {
            return containsAny(normalizedCompetitionId, idHints) || containsAny(normalizedCompetitionName, nameHints);
        }

        private boolean containsAny(String value, List<String> hints) {
            return hints.stream().map(this::normalizeHint).anyMatch(value::contains);
        }

        private String normalizeHint(String hint) {
            return hint.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", " ").trim();
        }
    }
}
