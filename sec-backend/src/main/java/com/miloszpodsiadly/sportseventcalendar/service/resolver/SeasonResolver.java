package com.miloszpodsiadly.sportseventcalendar.service.resolver;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Season;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.SeasonResolutionRequest;

public interface SeasonResolver {

    Season resolve(SeasonResolutionRequest request);
}
