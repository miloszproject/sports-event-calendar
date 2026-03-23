package com.miloszpodsiadly.sportseventcalendar.service.resolver.impl;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Stage;
import com.miloszpodsiadly.sportseventcalendar.repository.StageRepository;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.StageResolutionRequest;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.StageResolver;
import org.springframework.stereotype.Component;

@Component
public class DatabaseStageResolver implements StageResolver {

    private final StageRepository stageRepository;

    public DatabaseStageResolver(StageRepository stageRepository) {
        this.stageRepository = stageRepository;
    }

    @Override
    public Stage resolve(StageResolutionRequest request) {
        if (request == null || request.season() == null) {
            return null;
        }

        String externalId = trimToNull(request.externalId());
        if (externalId != null) {
            String stageName = trimToNull(request.name());
            return stageRepository.findBySeasonIdAndExternalId(request.season().getId(), externalId)
                .orElseGet(() -> stageRepository.save(new Stage(
                    request.season(),
                    stageName != null ? stageName : externalId,
                    externalId,
                    request.ordering()
                )));
        }

        String name = trimToNull(request.name());
        if (name == null) {
            return null;
        }

        return stageRepository.findBySeasonIdAndNameIgnoreCase(request.season().getId(), name)
            .orElseGet(() -> stageRepository.save(new Stage(request.season(), name, null, request.ordering())));
    }

    private String trimToNull(String value) {
        if (value == null) {
            return null;
        }
        String trimmed = value.trim();
        return trimmed.isEmpty() ? null : trimmed;
    }
}
