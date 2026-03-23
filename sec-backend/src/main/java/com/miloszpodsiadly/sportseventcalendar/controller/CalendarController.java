package com.miloszpodsiadly.sportseventcalendar.controller;

import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarDayResponse;
import com.miloszpodsiadly.sportseventcalendar.dto.response.CalendarMonthResponse;
import com.miloszpodsiadly.sportseventcalendar.service.CalendarService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/api/calendar")
public class CalendarController {

    private final CalendarService calendarService;

    public CalendarController(CalendarService calendarService) {
        this.calendarService = calendarService;
    }

    @GetMapping("/month")
    public CalendarMonthResponse getMonth(
        @RequestParam int year,
        @RequestParam int month,
        @RequestParam(required = false) String sport,
        @RequestParam(required = false) String competition,
        @RequestParam(required = false) Integer season
    ) {
        return calendarService.getMonth(year, month, sport, competition, season);
    }

    @GetMapping("/day")
    public CalendarDayResponse getDay(
        @RequestParam LocalDate date,
        @RequestParam(required = false) String sport,
        @RequestParam(required = false) String competition,
        @RequestParam(required = false) Integer season
    ) {
        return calendarService.getDay(date, sport, competition, season);
    }
}
