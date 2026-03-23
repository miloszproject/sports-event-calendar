package com.miloszpodsiadly.sportseventcalendar.service.resolver;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Competition;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.CompetitionResolutionRequest;

public interface CompetitionResolver {

    Competition resolve(CompetitionResolutionRequest request);
}
