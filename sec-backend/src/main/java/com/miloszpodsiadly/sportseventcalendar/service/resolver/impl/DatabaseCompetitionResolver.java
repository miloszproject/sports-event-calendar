package com.miloszpodsiadly.sportseventcalendar.service.resolver.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;
import com.miloszpodsiadly.sportseventcalendar.domain.entity.Sport;
import com.miloszpodsiadly.sportseventcalendar.repository.CompetitionRepository;
import com.miloszpodsiadly.sportseventcalendar.repository.SportRepository;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.CompetitionResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.CompetitionResolver;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class DatabaseCompetitionResolver implements CompetitionResolver {

    private final CompetitionRepository competitionRepository;
    private final SportRepository sportRepository;

    public DatabaseCompetitionResolver(CompetitionRepository competitionRepository, SportRepository sportRepository) {
        this.competitionRepository = competitionRepository;
        this.sportRepository = sportRepository;
    }

    @Override
    public Competition resolve(CompetitionResolutionRequest request) {
        Sport sport = resolveSport(request.sport());
        String originCompetitionId = trimToNull(request.originCompetitionId());
        if (originCompetitionId != null) {
            return competitionRepository.findByOriginCompetitionId(originCompetitionId)
                .orElseGet(() -> competitionRepository.save(new Competition(
                    buildCompetitionKey(request.sport(), request.name()),
                    request.name().trim(),
                    sport,
                    request.competitionType().trim(),
                    request.scope().trim(),
                    originCompetitionId
                )));
        }

        String businessKey = buildCompetitionKey(request.sport(), request.name());
        return competitionRepository.findByBusinessKey(businessKey)
            .orElseGet(() -> competitionRepository.save(new Competition(
                businessKey,
                request.name().trim(),
                sport,
                request.competitionType().trim(),
                request.scope().trim(),
                null
            )));
    }

    private Sport resolveSport(String sportValue) {
        String normalizedCode = normalizeToken(sportValue);
        return sportRepository.findByCode(normalizedCode)
            .or(() -> sportRepository.findByNameIgnoreCase(sportValue.trim()))
            .orElseGet(() -> sportRepository.save(new Sport(normalizedCode, toDisplayName(sportValue))));
    }

    private String buildCompetitionKey(String sport, String competitionName) {
        return normalizeToken(sport) + ":" + normalizeToken(competitionName);
    }

    private String toDisplayName(String value) {
        String trimmed = value.trim();
        if (trimmed.isEmpty()) {
            return trimmed;
        }
        return Character.toUpperCase(trimmed.charAt(0)) + trimmed.substring(1);
    }

    private String normalizeToken(String value) {
        return value.trim().toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9]+", "-");
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
