package com.miloszpodsiadly.sportseventcalendar.service.resolver;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Team;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.TeamResolutionRequest;

public interface TeamResolver {

    Team resolve(TeamResolutionRequest request);
}
