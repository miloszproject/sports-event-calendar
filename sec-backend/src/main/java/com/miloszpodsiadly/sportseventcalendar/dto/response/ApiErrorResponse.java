package com.miloszpodsiadly.sportseventcalendar.dto.response;

import java.time.LocalDateTime;
import java.util.List;

public record ApiErrorResponse(
    String message,
    int status,
    LocalDateTime timestamp,
    List<String> details
) {
}
