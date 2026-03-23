package com.miloszpodsiadly.sportseventcalendar.service.resolver.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.repository.TeamRepository;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.TeamResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.TeamResolver;
import org.springframework.stereotype.Component;

import java.util.Locale;

@Component
public class DatabaseTeamResolver implements TeamResolver {

    private final TeamRepository teamRepository;

    public DatabaseTeamResolver(TeamRepository teamRepository) {
        this.teamRepository = teamRepository;
    }

    @Override
    public Team resolve(TeamResolutionRequest request) {
        if (request == null || trimToNull(request.name()) == null) {
            return null;
        }

        String slug = trimToNull(request.slug());
        if (slug != null) {
            return teamRepository.findBySlug(slug)
                .orElseGet(() -> teamRepository.save(buildTeam(request, slug)));
        }

        String name = request.name().trim();
        return teamRepository.findByNameIgnoreCase(name)
            .orElseGet(() -> teamRepository.save(buildTeam(request, null)));
    }

    private Team buildTeam(TeamResolutionRequest request, String slug) {
        return new Team(
            request.name().trim(),
            trimToNull(request.officialName()),
            slug,
            trimToNull(request.shortName()),
            normalizeCountryCode(request.countryCode())
        );
    }

    private String normalizeCountryCode(String countryCode) {
        return countryCode == null ? null : countryCode.trim().toUpperCase(Locale.ROOT);
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
