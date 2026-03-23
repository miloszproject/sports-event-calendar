package com.miloszpodsiadly.sportseventcalendar.repository;

import com.miloszpodsiadly.sportseventcalendar.domain.entity.Venue;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface VenueRepository extends JpaRepository<Venue, Long> {

    Optional<Venue> findByNameIgnoreCase(String name);
}
