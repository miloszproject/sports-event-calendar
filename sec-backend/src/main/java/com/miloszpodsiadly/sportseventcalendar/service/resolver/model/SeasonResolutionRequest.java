package com.miloszpodsiadly.sportseventcalendar.service.resolver.model;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;

public record SeasonResolutionRequest(
    Competition competition,
    Integer yearStart
) {
}
