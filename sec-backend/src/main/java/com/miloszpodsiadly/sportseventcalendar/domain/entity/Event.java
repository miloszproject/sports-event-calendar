package com.miloszpodsiadly.sportseventcalendar.domain.entity;

import com.miloszpodsiadly.sportseventcalendar.domain.enums.EventStatus;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Entity
@Table(name = "event")
public class Event {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "_competition_id", nullable = false)
    private Competition competition;

    @ManyToOne(optional = false)
    @JoinColumn(name = "_season_id", nullable = false)
    private Season season;

    @ManyToOne
    @JoinColumn(name = "_stage_id")
    private Stage stage;

    @ManyToOne
    @JoinColumn(name = "_home_team_id")
    private Team homeTeam;

    @ManyToOne
    @JoinColumn(name = "_away_team_id")
    private Team awayTeam;

    @ManyToOne
    @JoinColumn(name = "_venue_id")
    private Venue venue;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 20)
    private EventStatus status;

    @Column(name = "start_time_utc", nullable = false)
    private LocalDateTime startTimeUtc;

    @Column(name = "date_venue", nullable = false)
    private LocalDate dateVenue;

    @Column(name = "time_venue_utc", nullable = false)
    private LocalTime timeVenueUtc;

    @Column(name = "time_venue_local")
    private LocalTime timeVenueLocal;

    @Column(name = "home_score")
    private Integer homeScore;

    @Column(name = "away_score")
    private Integer awayScore;

    @Column(name = "created_at", nullable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    protected Event() {
    }

    public Event(
        Competition competition,
        Season season,
        Stage stage,
        Team homeTeam,
        Team awayTeam,
        Venue venue,
        EventStatus status,
        LocalDateTime startTimeUtc,
        LocalDate dateVenue,
        LocalTime timeVenueUtc,
        LocalTime timeVenueLocal,
        Integer homeScore,
        Integer awayScore
    ) {
        this.competition = competition;
        this.season = season;
        this.stage = stage;
        this.homeTeam = homeTeam;
        this.awayTeam = awayTeam;
        this.venue = venue;
        this.status = status;
        this.startTimeUtc = startTimeUtc;
        this.dateVenue = dateVenue;
        this.timeVenueUtc = timeVenueUtc;
        this.timeVenueLocal = timeVenueLocal;
        this.homeScore = homeScore;
        this.awayScore = awayScore;
    }

    @PrePersist
    void onCreate() {
        LocalDateTime now = LocalDateTime.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = LocalDateTime.now();
    }

    public Long getId() {
        return id;
    }

    public Competition getCompetition() {
        return competition;
    }

    public Stage getStage() {
        return stage;
    }

    public Team getHomeTeam() {
        return homeTeam;
    }

    public Team getAwayTeam() {
        return awayTeam;
    }

    public Venue getVenue() {
        return venue;
    }

    public Season getSeason() {
        return season;
    }

    public EventStatus getStatus() {
        return status;
    }

    public void updateStatus(EventStatus status) {
        this.status = status;
    }

    public LocalDateTime getStartTimeUtc() {
        return startTimeUtc;
    }

    public LocalDate getDateVenue() {
        return dateVenue;
    }

    public LocalTime getTimeVenueUtc() {
        return timeVenueUtc;
    }

    public LocalTime getTimeVenueLocal() {
        return timeVenueLocal;
    }

    public Integer getHomeScore() {
        return homeScore;
    }

    public Integer getAwayScore() {
        return awayScore;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
}
