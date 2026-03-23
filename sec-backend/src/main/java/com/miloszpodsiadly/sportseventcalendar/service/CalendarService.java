package com.miloszpodsiadly.sportseventcalendar.service;

import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarDayResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarMonthResponse;

import java.time.LocalDate;

public interface CalendarService {

    CalendarMonthResponse getMonth(int year, int month, String sport, String competition, Integer season);

    CalendarDayResponse getDay(LocalDate date, String sport, String competition, Integer season);
}
