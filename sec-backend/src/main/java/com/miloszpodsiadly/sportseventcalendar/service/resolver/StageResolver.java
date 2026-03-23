package com.miloszpodsiadly.sportseventcalendar.service.resolver;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Stage;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.StageResolutionRequest;

public interface StageResolver {

    Stage resolve(StageResolutionRequest request);
}
