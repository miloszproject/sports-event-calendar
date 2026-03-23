package com.miloszpodsiadly.sportseventcalendar.service.resolver.model;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;

public record StageResolutionRequest(
    Season season,
    String name,
    String externalId,
    Integer ordering
) {
}
