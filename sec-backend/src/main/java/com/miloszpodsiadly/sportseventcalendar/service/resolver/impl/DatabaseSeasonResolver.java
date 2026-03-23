package com.miloszpodsiadly.sportseventcalendar.service.resolver.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import com.miloszpodsiadly.sportseventcalendar.repository.SeasonRepository;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.SeasonResolver;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.SeasonResolutionRequest;
import org.springframework.stereotype.Component;

@Component
public class DatabaseSeasonResolver implements SeasonResolver {

    private final SeasonRepository seasonRepository;

    public DatabaseSeasonResolver(SeasonRepository seasonRepository) {
        this.seasonRepository = seasonRepository;
    }

    @Override
    public Season resolve(SeasonResolutionRequest request) {
        return seasonRepository.findByCompetitionIdAndYearStart(request.competition().getId(), request.yearStart())
            .orElseGet(() -> seasonRepository.save(new Season(
                request.competition(),
                buildSeasonName(request.yearStart()),
                request.yearStart(),
                request.yearStart() + 1,
                false
            )));
    }

    private String buildSeasonName(Integer yearStart) {
        return yearStart + "/" + (yearStart + 1);
    }
}
