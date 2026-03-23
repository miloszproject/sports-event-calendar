package com.miloszpodsiadly.sportseventcalendar.service.resolver;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import com.miloszpodsiadly.sportseventcalendar.service.resolver.model.VenueResolutionRequest;

public interface VenueResolver {

    Venue resolve(VenueResolutionRequest request);
}
