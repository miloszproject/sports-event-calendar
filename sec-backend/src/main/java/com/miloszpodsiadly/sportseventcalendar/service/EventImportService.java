package com.miloszpodsiadly.sportseventcalendar.service;

import com.miloszpodsiadly.sportseventcalendar.dto.importing.ImportEventsRequest;
import com.miloszpodsiadly.sportseventcalendar.dto.response.ImportEventsResponse;

public interface EventImportService {

    ImportEventsResponse importEvents(ImportEventsRequest request);
}
