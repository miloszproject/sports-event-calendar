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
@Table(name = "stage")
public class Stage {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(optional = false)
    @JoinColumn(name = "_season_id", nullable = false)
    private Season season;

    @Column(nullable = false, length = 120)
    private String name;

    @Column(name = "external_id", length = 120)
    private String externalId;

    @Column(name = "ordering")
    private Integer ordering;

    protected Stage() {
    }

    public Stage(Season season, String name, String externalId, Integer ordering) {
        this.season = season;
        this.name = name;
        this.externalId = externalId;
        this.ordering = ordering;
    }

    public Long getId() {
        return id;
    }

    public Season getSeason() {
        return season;
    }

    public String getName() {
        return name;
    }

    public String getExternalId() {
        return externalId;
    }

    public Integer getOrdering() {
        return ordering;
    }
}
