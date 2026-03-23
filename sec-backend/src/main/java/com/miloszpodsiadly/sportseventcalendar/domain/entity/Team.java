package com.miloszpodsiadly.sportseventcalendar.domain.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "team")
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 160)
    private String name;

    @Column(name = "official_name", length = 200)
    private String officialName;

    @Column(length = 160, unique = true)
    private String slug;

    @Column(name = "short_name", length = 40)
    private String shortName;

    @Column(name = "country_code", length = 3)
    private String countryCode;

    protected Team() {
    }

    public Team(String name, String officialName, String slug, String shortName, String countryCode) {
        this.name = name;
        this.officialName = officialName;
        this.slug = slug;
        this.shortName = shortName;
        this.countryCode = countryCode;
    }

    public Long getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getOfficialName() {
        return officialName;
    }

    public String getSlug() {
        return slug;
    }

    public String getShortName() {
        return shortName;
    }

    public String getCountryCode() {
        return countryCode;
    }
}
