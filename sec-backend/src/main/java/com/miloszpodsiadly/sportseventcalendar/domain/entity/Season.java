package com.miloszpodsiadly.sportseventcalendar.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "season")
public class Season {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "_competition_id", nullable = false)
    private Competition competition;

    @Column(nullable = false, length = 40)
    private String name;

    @Column(name = "year_start", nullable = false)
    private Integer yearStart;

    @Column(name = "year_end")
    private Integer yearEnd;

    @Column(name = "is_current", nullable = false)
    private boolean current;

    protected Season() {
    }

    public Season(Competition competition, String name, Integer yearStart, Integer yearEnd, boolean current) {
        this.competition = competition;
        this.name = name;
        this.yearStart = yearStart;
        this.yearEnd = yearEnd;
        this.current = current;
    }

    public Long getId() {
        return id;
    }

    public Competition getCompetition() {
        return competition;
    }

    public String getName() {
        return name;
    }

    public Integer getYearStart() {
        return yearStart;
    }

    public Integer getYearEnd() {
        return yearEnd;
    }

    public boolean isCurrent() {
        return current;
    }
}
