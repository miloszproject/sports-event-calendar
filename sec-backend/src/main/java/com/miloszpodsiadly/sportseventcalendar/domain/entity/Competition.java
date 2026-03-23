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
@Table(name = "competition")
public class Competition {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "business_key", nullable = false, unique = true, length = 120)
    private String businessKey;

    @Column(nullable = false, length = 160)
    private String name;

    @ManyToOne(optional = false)
    @JoinColumn(name = "_sport_id", nullable = false)
    private Sport sport;

    @Column(name = "competition_type", nullable = false, length = 30)
    private String competitionType;

    @Column(nullable = false, length = 20)
    private String scope;

    @Column(name = "country_code", length = 3)
    private String countryCode;

    @Column(name = "level")
    private Integer level;

    @Column(name = "origin_competition_id", length = 120)
    private String originCompetitionId;

    protected Competition() {
    }

    public Competition(String businessKey, String name, Sport sport, String competitionType, String scope, String originCompetitionId) {
        this(businessKey, name, sport, competitionType, scope, null, null, originCompetitionId);
    }

    public Competition(String businessKey, String name, Sport sport, String competitionType, String scope, String countryCode, Integer level, String originCompetitionId) {
        this.businessKey = businessKey;
        this.name = name;
        this.sport = sport;
        this.competitionType = competitionType;
        this.scope = scope;
        this.countryCode = countryCode;
        this.level = level;
        this.originCompetitionId = originCompetitionId;
    }

    public Long getId() {
        return id;
    }

    public String getBusinessKey() {
        return businessKey;
    }

    public String getName() {
        return name;
    }

    public Sport getSport() {
        return sport;
    }

    public String getCompetitionType() {
        return competitionType;
    }

    public String getScope() {
        return scope;
    }

    public String getCountryCode() {
        return countryCode;
    }

    public Integer getLevel() {
        return level;
    }

    public String getOriginCompetitionId() {
        return originCompetitionId;
    }
}
